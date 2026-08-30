package com.financeiro.despesas.assistente;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * "Melhorar texto": manda um texto curto pra Claude e devolve a versão
 * revisada (ortografia, acentuação, pontuação, capitalização e clareza),
 * mantendo o sentido e um tamanho parecido. Chamada única, sem histórico e
 * sem tools — diferente do chat do {@link AssistenteService}.
 */
@Service
@RequiredArgsConstructor
public class RevisorTextoService {

    private static final String PROMPT_BASE = """
            Você revisa textos curtos de um app de finanças pessoal. Corrija ortografia,
            acentuação, pontuação e capitalização e melhore a clareza, mantendo o SENTIDO
            e um tamanho parecido com o original. Não invente informação nem adicione
            dados que não estão no texto. Não use markdown. Se o texto já estiver bom,
            devolva-o igual. Responda APENAS com o texto corrigido, sem aspas, sem
            explicação e sem comentários.""";

    private final AnthropicClient anthropicClient;

    @Value("${anthropic.model-revisor:claude-haiku-4-5-20251001}")
    private String model;

    public String revisar(String texto, String contexto) {
        String entrada = texto == null ? "" : texto.strip();
        if (entrada.isBlank()) {
            return entrada;
        }

        MessageCreateParams params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(300L)
                .system(PROMPT_BASE + dicaDoContexto(contexto))
                .messages(List.of(MessageParam.builder()
                        .role(MessageParam.Role.USER)
                        .content(entrada)
                        .build()))
                .build();

        Message resposta = anthropicClient.messages().create(params);
        return tirarAspas(extrairTexto(resposta)).strip();
    }

    private String dicaDoContexto(String contexto) {
        if (contexto == null) {
            return "";
        }
        return switch (contexto) {
            case "descricao" -> " O texto é o nome curto de uma despesa (2 a 5 palavras); mantenha curto.";
            case "observacao" -> " O texto é uma observação livre; pode ter uma ou duas frases.";
            default -> "";
        };
    }

    private String extrairTexto(Message resposta) {
        StringBuilder sb = new StringBuilder();
        for (var bloco : resposta.content()) {
            bloco.text().ifPresent(t -> sb.append(t.text()));
        }
        return sb.toString();
    }

    /** O modelo às vezes embrulha a resposta em aspas — tira uma camada. */
    private String tirarAspas(String s) {
        String t = s.strip();
        if (t.length() >= 2) {
            char ini = t.charAt(0);
            char fim = t.charAt(t.length() - 1);
            boolean par = (ini == '"' && fim == '"')
                    || (ini == '\'' && fim == '\'')
                    || (ini == '“' && fim == '”')
                    || (ini == '«' && fim == '»');
            if (par) {
                return t.substring(1, t.length() - 1);
            }
        }
        return t;
    }
}
