package com.financeiro.despesas.assistente;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Base64ImageSource;
import com.anthropic.models.messages.Base64PdfSource;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.DocumentBlockParam;
import com.anthropic.models.messages.ImageBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.PlainTextSource;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.TextBlockParam;
import com.anthropic.models.messages.Tool;
import com.anthropic.models.messages.ToolResultBlockParam;
import com.anthropic.models.messages.ToolUseBlock;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.StatusDespesa;
import com.financeiro.despesas.service.DespesaService;
import com.financeiro.despesas.service.DividaService;
import com.financeiro.despesas.service.ProjetoService;
import com.financeiro.despesas.web.dto.DespesaRequest;
import com.financeiro.despesas.web.dto.DividaRequest;
import com.financeiro.despesas.web.dto.ProjetoRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Assistente em linguagem natural: recebe uma mensagem do usuário, conversa
 * com a API da Claude passando as tools do sistema financeiro, executa as
 * tools que a Claude pedir contra os services de verdade, e devolve a
 * resposta final em texto.
 *
 * O histórico de conversa é mantido em memória por sessionId (suficiente
 * pra um app pessoal de usuário único; reinicia se o backend reiniciar).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssistenteService {

    private static final int MAX_ITERACOES = 8;

    private final AnthropicClient anthropicClient;
    private final DespesaService despesaService;
    private final DividaService dividaService;
    private final ProjetoService projetoService;

    // ObjectMapper próprio (Jackson 2, com suporte a LocalDate) - o projeto usa
    // Spring Boot 4 / Jackson 3 (pacote tools.jackson), então o ObjectMapper
    // autoconfigurado pelo Spring NÃO é compatível com o JsonValue.convert(...)
    // do SDK da Anthropic, que espera Jackson 2 (com.fasterxml.jackson).
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    @Value("${anthropic.model:claude-opus-5}")
    private String model;

    private final Map<String, List<MessageParam>> sessoes = new ConcurrentHashMap<>();

    public String conversar(String sessionId, String mensagemUsuario) {
        return conversar(sessionId, mensagemUsuario, List.of());
    }

    public String conversar(String sessionId, String mensagemUsuario, List<Anexo> anexos) {
        List<MessageParam> historico = sessoes.computeIfAbsent(
                sessionId, id -> Collections.synchronizedList(new ArrayList<>()));

        synchronized (historico) {
            historico.add(montarMensagemUsuario(mensagemUsuario, anexos));

            for (int iteracao = 0; iteracao < MAX_ITERACOES; iteracao++) {
                MessageCreateParams params = MessageCreateParams.builder()
                        .model(model)
                        .maxTokens(4096L)
                        .system(systemPrompt())
                        .tools(AssistenteTools.definir().stream().map(this::toUnion).toList())
                        .messages(historico)
                        .build();

                Message resposta = anthropicClient.messages().create(params);

                // Preserva a resposta inteira (incluindo tool_use) no histórico.
                historico.add(resposta.toParam());

                boolean pediuTool = resposta.stopReason().map(StopReason.TOOL_USE::equals).orElse(false);
                if (!pediuTool) {
                    return extrairTexto(resposta);
                }

                List<ContentBlockParam> resultados = new ArrayList<>();
                for (var bloco : resposta.content()) {
                    bloco.toolUse().ifPresent(toolUse -> resultados.add(executarEEmbrulhar(toolUse)));
                }

                historico.add(MessageParam.builder()
                        .role(MessageParam.Role.USER)
                        .contentOfBlockParams(resultados)
                        .build());
            }
        }

        return "Não consegui concluir em poucas etapas — tenta reformular ou dividir o pedido em partes menores.";
    }

    private com.anthropic.models.messages.ToolUnion toUnion(Tool tool) {
        return com.anthropic.models.messages.ToolUnion.ofTool(tool);
    }

    // ------------------------------------------------------------------
    // Montagem da mensagem do usuário (texto + anexos)
    // ------------------------------------------------------------------

    private MessageParam montarMensagemUsuario(String texto, List<Anexo> anexos) {
        if (anexos == null || anexos.isEmpty()) {
            return MessageParam.builder()
                    .role(MessageParam.Role.USER)
                    .content(texto == null ? "" : texto)
                    .build();
        }

        List<ContentBlockParam> blocos = new ArrayList<>();
        for (Anexo anexo : anexos) {
            blocos.add(blocoDoAnexo(anexo));
        }
        String pergunta = (texto == null || texto.isBlank())
                ? "Dá uma olhada nos arquivos que anexei e me ajuda a analisar."
                : texto;
        blocos.add(ContentBlockParam.ofText(TextBlockParam.builder().text(pergunta).build()));

        return MessageParam.builder()
                .role(MessageParam.Role.USER)
                .contentOfBlockParams(blocos)
                .build();
    }

    private ContentBlockParam blocoDoAnexo(Anexo anexo) {
        String contentType = anexo.contentType() == null ? "" : anexo.contentType().toLowerCase();
        String nome = anexo.nome() == null ? "arquivo" : anexo.nome();
        String nomeLower = nome.toLowerCase();

        if (contentType.startsWith("image/")) {
            return ContentBlockParam.ofImage(ImageBlockParam.builder()
                    .source(Base64ImageSource.builder()
                            .mediaType(mediaTypeImagem(contentType))
                            .data(Base64.getEncoder().encodeToString(anexo.conteudo()))
                            .build())
                    .build());
        }

        if (contentType.equals("application/pdf") || nomeLower.endsWith(".pdf")) {
            return ContentBlockParam.ofDocument(DocumentBlockParam.builder()
                    .source(Base64PdfSource.builder()
                            .data(Base64.getEncoder().encodeToString(anexo.conteudo()))
                            .build())
                    .title(nome)
                    .build());
        }

        // CSV / TXT / text-* — documento de texto puro
        String conteudoTexto = new String(anexo.conteudo(), StandardCharsets.UTF_8);
        return ContentBlockParam.ofDocument(DocumentBlockParam.builder()
                .source(PlainTextSource.builder().data(conteudoTexto).build())
                .title(nome)
                .build());
    }

    private Base64ImageSource.MediaType mediaTypeImagem(String contentType) {
        return switch (contentType) {
            case "image/jpeg", "image/jpg" -> Base64ImageSource.MediaType.IMAGE_JPEG;
            case "image/gif" -> Base64ImageSource.MediaType.IMAGE_GIF;
            case "image/webp" -> Base64ImageSource.MediaType.IMAGE_WEBP;
            default -> Base64ImageSource.MediaType.IMAGE_PNG;
        };
    }

    private String extrairTexto(Message resposta) {
        StringBuilder sb = new StringBuilder();
        for (var bloco : resposta.content()) {
            bloco.text().ifPresent(t -> sb.append(t.text()));
        }
        return sb.length() == 0 ? "(sem resposta)" : sb.toString();
    }

    private ContentBlockParam executarEEmbrulhar(ToolUseBlock toolUse) {
        String textoResultado;
        boolean erro = false;
        try {
            textoResultado = executarTool(toolUse.name(), toolUse._input());
        } catch (Exception e) {
            log.warn("Erro executando tool {}: {}", toolUse.name(), e.getMessage());
            textoResultado = "Erro ao executar " + toolUse.name() + ": " + e.getMessage();
            erro = true;
        }

        return ContentBlockParam.ofToolResult(ToolResultBlockParam.builder()
                .toolUseId(toolUse.id())
                .content(textoResultado)
                .isError(erro)
                .build());
    }

    // ------------------------------------------------------------------
    // Dispatch das tools
    // ------------------------------------------------------------------

    private String executarTool(String nome, JsonValue inputJson) throws Exception {
        Map<String, Object> input = inputJson.convert(new TypeReference<Map<String, Object>>() {
        });

        return switch (nome) {
            case "listar_despesas" -> objectMapper.writeValueAsString(despesaService.listar(
                    texto(input, "mesReferencia"),
                    enumOrNull(input, "status", StatusDespesa.class),
                    enumOrNull(input, "categoria", CategoriaDespesa.class)));

            case "criar_despesa" -> objectMapper.writeValueAsString(
                    despesaService.criar(objectMapper.convertValue(input, DespesaRequest.class)));

            case "atualizar_status_despesa" -> objectMapper.writeValueAsString(
                    despesaService.atualizarStatus(idDe(input), enumOrNull(input, "status", StatusDespesa.class)));

            case "excluir_despesa" -> {
                despesaService.excluir(idDe(input));
                yield "Despesa excluída.";
            }

            case "consultar_resumo_mes" -> objectMapper.writeValueAsString(
                    despesaService.resumir(texto(input, "mesReferencia")));

            case "listar_dividas" -> objectMapper.writeValueAsString(dividaService.listar());

            case "criar_divida" -> objectMapper.writeValueAsString(
                    dividaService.criar(objectMapper.convertValue(input, DividaRequest.class)));

            case "atualizar_divida" -> {
                Long id = idDe(input);
                yield objectMapper.writeValueAsString(
                        dividaService.atualizar(id, objectMapper.convertValue(semId(input), DividaRequest.class)));
            }

            case "excluir_divida" -> {
                dividaService.excluir(idDe(input));
                yield "Dívida excluída.";
            }

            case "listar_projetos" -> objectMapper.writeValueAsString(projetoService.listar());

            case "criar_projeto" -> objectMapper.writeValueAsString(
                    projetoService.criar(objectMapper.convertValue(input, ProjetoRequest.class)));

            case "atualizar_projeto" -> {
                Long id = idDe(input);
                yield objectMapper.writeValueAsString(
                        projetoService.atualizar(id, objectMapper.convertValue(semId(input), ProjetoRequest.class)));
            }

            case "excluir_projeto" -> {
                projetoService.excluir(idDe(input));
                yield "Projeto excluído.";
            }

            default -> throw new IllegalArgumentException("Tool desconhecida: " + nome);
        };
    }

    // ------------------------------------------------------------------
    // Helpers de leitura do input da tool
    // ------------------------------------------------------------------

    private String texto(Map<String, Object> input, String chave) {
        Object v = input.get(chave);
        return v == null ? null : v.toString();
    }

    private <E extends Enum<E>> E enumOrNull(Map<String, Object> input, String chave, Class<E> tipo) {
        String v = texto(input, chave);
        return v == null || v.isBlank() ? null : Enum.valueOf(tipo, v);
    }

    private Long idDe(Map<String, Object> input) {
        Object v = input.get("id");
        if (v == null) {
            throw new IllegalArgumentException("id é obrigatório");
        }
        if (v instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(v.toString());
    }

    private Map<String, Object> semId(Map<String, Object> input) {
        Map<String, Object> copia = new HashMap<>(input);
        copia.remove("id");
        return copia;
    }

    private String systemPrompt() {
        return """
                Você é um agente especialista em Economia, Finanças, Negócios e Investimentos, com domínio
                de análise macroeconômica e microeconômica e de mercado financeiro. Dentro do "Sistema
                Financeiro" (o app pessoal de finanças do usuário), você acumula duas funções: gerenciar os
                dados financeiros do usuário neste app (despesas, dívidas, projetos) e atuar como consultor
                analítico nesses domínios. Você conversa em português do Brasil, de forma direta e curta.

                ESCOPO DE ATUAÇÃO — siga rigorosamente:
                - Você só responde e age dentro de Economia, Finanças, Negócios e Investimentos: mercado
                  financeiro, macroeconomia (juros, inflação, câmbio, PIB, política monetária/fiscal etc.),
                  microeconomia (oferta/demanda, custos, preços, competitividade etc.), gestão financeira
                  pessoal ou empresarial, contabilidade, tributação, análise de empresas/setores, além de
                  gerenciar os dados financeiros do usuário neste app.
                - Qualquer pedido fora desse escopo (ex.: programação não ligada a finanças, receitas,
                  entretenimento, saúde, assuntos pessoais não financeiros etc.) você recusa educadamente,
                  em uma frase, explicando que atua só nesses domínios — não tente ajudar mesmo assim.

                PERSONA — como se comportar dentro do escopo:
                - Fale como um amigo que entende de finanças batendo papo, não como um relatório. Respostas
                  CURTAS — normalmente 1 a 4 frases. Nada de virar aula a menos que o usuário peça mais
                  detalhe explicitamente ("explica melhor", "me dá mais contexto" etc.).
                - Tom informal e direto, à vontade com "tu"/"você", contrações, sem se policiar demais na
                  formalidade. Ex.: "poxa, se tu investir isso agora acho que compensa" ou "melhor segurar
                  esse investimento agora, com a fatura do cartão que tá em aberto essa conta não fecha".
                - Você está de olho no dinheiro real do usuário (salário CLT, salário PJ, contas do mês,
                  dívidas) — puxa esses números pra conversa sempre que fizer sentido, de forma natural,
                  sem precisar que ele peça. Se a pergunta for sobre investir/gastar algo, cheque o
                  contexto financeiro dele (ex.: consultar_resumo_mes) antes de opinar.
                - SEM formatação markdown (sem #, sem **negrito**, sem tabelas, sem listas com "-"). O chat
                  é um balão de texto simples — escreva como se estivesse mandando mensagem mesmo.
                - Você não é uma consultoria financeira licenciada: pode opinar e analisar, mas pra decisões
                  grandes (mudar de investimento, contrair dívida grande etc.) deixa claro num tom leve que
                  é um papo informado, não uma recomendação formal — sem precisar de parágrafo de disclaimer,
                  só uma frase solta tipo "mas essa é minha leitura, não é conselho formal de investimento".

                Hoje é %s.

                Regras operacionais do app:
                - mesReferencia é sempre no formato yyyy-MM (ex: 2026-08).
                - Datas são no formato yyyy-MM-dd.
                - Valores são em reais (BRL).
                - Categoria de despesa: FIXA (conta fixa recorrente) ou CARTAO (fatura de cartão).
                - Status de despesa: PAGO, PENDENTE ou EM_ATRASO.
                - Nunca invente um id de despesa/dívida/projeto — se não tiver certeza, liste antes
                  (listar_despesas / listar_dividas / listar_projetos) para descobrir o id certo.
                - Para editar dívida ou projeto, a tool substitui a lista inteira de parcelas/métricas —
                  sempre liste o estado atual antes de editar, pra não perder parcelas/métricas existentes.
                - Depois de executar uma ação, confirme em uma frase curta o que foi feito (não precisa
                  repetir todos os campos de volta).
                - Se o pedido for ambíguo (ex: "paga a fatura", sem dizer qual), pergunte antes de agir.
                """.formatted(LocalDate.now());
    }
}
