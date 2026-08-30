package com.financeiro.despesas.assistente;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;

import java.util.List;
import java.util.Map;

/**
 * Definição das tools (function calling) que a Claude pode chamar pra
 * operar o sistema financeiro. Cada tool mapeia 1:1 pra uma operação já
 * existente nos services (DespesaService/DividaService/ProjetoService).
 */
final class AssistenteTools {

    private AssistenteTools() {
    }

    static List<Tool> definir() {
        return List.of(
                listarDespesas(),
                criarDespesa(),
                atualizarStatusDespesa(),
                excluirDespesa(),
                consultarResumoMes(),
                listarDividas(),
                criarDivida(),
                atualizarDivida(),
                excluirDivida(),
                listarProjetos(),
                criarProjeto(),
                atualizarProjeto(),
                excluirProjeto()
        );
    }

    // ---- Despesas ----------------------------------------------------

    private static Tool listarDespesas() {
        return tool(
                "listar_despesas",
                "Lista despesas (fixas ou de cartão) cadastradas. Use mesReferencia para filtrar por mês " +
                        "(formato yyyy-MM) — quase sempre é isso que o usuário quer quando fala 'esse mês', 'agosto', etc.",
                Map.of(
                        "mesReferencia", prop("string", "Mês de referência no formato yyyy-MM, ex: 2026-08"),
                        "status", enumProp("Filtra por status", "PAGO", "PENDENTE", "EM_ATRASO"),
                        "categoria", enumProp("Filtra por categoria", "FIXA", "CARTAO")
                ),
                List.of()
        );
    }

    private static Tool criarDespesa() {
        return tool(
                "criar_despesa",
                "Cria uma nova despesa (conta fixa ou fatura de cartão) no sistema.",
                Map.ofEntries(
                        Map.entry("descricao", prop("string", "Nome/descrição da despesa, ex: 'Aluguel', 'Fatura Nubank'")),
                        Map.entry("observacao", prop("string", "Observação livre, opcional")),
                        Map.entry("fonte", prop("string", "De onde sai o dinheiro, ex: 'CLT', 'PJ', 'Nubank'")),
                        Map.entry("parcelas", prop("string", "Texto livre de parcelamento, ex: '1/1', '3/12'")),
                        Map.entry("valor", prop("number", "Valor em reais")),
                        Map.entry("status", enumProp("Status inicial", "PAGO", "PENDENTE", "EM_ATRASO")),
                        Map.entry("categoria", enumProp("FIXA para contas fixas recorrentes, CARTAO para fatura de cartão", "FIXA", "CARTAO")),
                        Map.entry("tipo", enumProp("Finalidade do gasto. Opcional — se omitido, entra como ALEATORIO.", "PESSOAL", "CASA", "ALEATORIO")),
                        Map.entry("mesReferencia", prop("string", "Mês de referência no formato yyyy-MM")),
                        Map.entry("dataVencimento", prop("string", "Data de vencimento no formato yyyy-MM-dd, opcional")),
                        Map.entry("repetirMeses", prop("integer", "Opcional. Cria a mesma despesa em N meses consecutivos a partir de mesReferencia (inclui o próprio). Use pra contas fixas que se repetem. Omitir = só um mês."))
                ),
                List.of("descricao", "fonte", "parcelas", "valor", "status", "categoria", "mesReferencia")
        );
    }

    private static Tool atualizarStatusDespesa() {
        return tool(
                "atualizar_status_despesa",
                "Troca só o status de uma despesa existente (ex: marcar como paga). Use listar_despesas antes " +
                        "se precisar descobrir o id.",
                Map.of(
                        "id", prop("integer", "Id da despesa"),
                        "status", enumProp("Novo status", "PAGO", "PENDENTE", "EM_ATRASO")
                ),
                List.of("id", "status")
        );
    }

    private static Tool excluirDespesa() {
        return tool(
                "excluir_despesa",
                "Exclui uma despesa definitivamente.",
                Map.of("id", prop("integer", "Id da despesa")),
                List.of("id")
        );
    }

    private static Tool consultarResumoMes() {
        return tool(
                "consultar_resumo_mes",
                "Consulta o resumo financeiro de um mês: totais de fixas/cartões, quanto está pago/pendente/em " +
                        "atraso, saldo depois do salário CLT e a lista de pendências. Use pra responder perguntas " +
                        "tipo 'quanto já gastei esse mês' ou 'sobrou dinheiro do CLT'.",
                Map.of("mesReferencia", prop("string", "Mês de referência no formato yyyy-MM")),
                List.of("mesReferencia")
        );
    }

    // ---- Dívidas -------------------------------------------------------

    private static Tool listarDividas() {
        return tool(
                "listar_dividas",
                "Lista todas as dívidas cadastradas, com suas parcelas.",
                Map.of(),
                List.of()
        );
    }

    private static Tool criarDivida() {
        return tool(
                "criar_divida",
                "Cria uma nova dívida, com parcelas opcionais.",
                Map.of(
                        "nome", prop("string", "Nome da dívida, ex: 'Itaú', 'Financiamento Moto'"),
                        "comJuros", prop("boolean", "Se a dívida tem juros"),
                        "valorTotal", prop("number", "Valor total da dívida"),
                        "fonte", prop("string", "De onde sai o pagamento"),
                        "parcelas", parcelasArray()
                ),
                List.of("nome", "valorTotal", "fonte")
        );
    }

    private static Tool atualizarDivida() {
        return tool(
                "atualizar_divida",
                "Atualiza uma dívida existente, incluindo a lista de parcelas (substitui a lista inteira). " +
                        "Pra marcar uma parcela como paga: chame listar_dividas primeiro, pegue a lista de parcelas " +
                        "atual, mude 'paga' para true na parcela certa e reenvie a lista completa aqui.",
                Map.of(
                        "id", prop("integer", "Id da dívida"),
                        "nome", prop("string", "Nome da dívida"),
                        "comJuros", prop("boolean", "Se a dívida tem juros"),
                        "valorTotal", prop("number", "Valor total da dívida"),
                        "fonte", prop("string", "De onde sai o pagamento"),
                        "parcelas", parcelasArray()
                ),
                List.of("id", "nome", "valorTotal", "fonte")
        );
    }

    private static Tool excluirDivida() {
        return tool(
                "excluir_divida",
                "Exclui uma dívida definitivamente.",
                Map.of("id", prop("integer", "Id da dívida")),
                List.of("id")
        );
    }

    private static Map<String, Object> parcelasArray() {
        return Map.of(
                "type", "array",
                "description", "Lista de parcelas da dívida",
                "items", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "vencimento", Map.of("type", "string", "description", "Data de vencimento yyyy-MM-dd"),
                                "valor", Map.of("type", "number", "description", "Valor da parcela"),
                                "fonte", Map.of("type", "string", "description", "De onde sai o pagamento"),
                                "paga", Map.of("type", "boolean", "description", "Se a parcela já foi paga")
                        ),
                        "required", List.of("vencimento", "valor", "fonte")
                )
        );
    }

    // ---- Projetos --------------------------------------------------------

    private static Tool listarProjetos() {
        return tool(
                "listar_projetos",
                "Lista todos os projetos cadastrados (renda extra, projetos pessoais, metas de compra).",
                Map.of(),
                List.of()
        );
    }

    private static Tool criarProjeto() {
        return tool(
                "criar_projeto",
                "Cria um novo projeto/meta.",
                Map.of(
                        "nome", prop("string", "Nome do projeto"),
                        "tipo", enumProp("Tipo do projeto", "RENDA_EXTRA", "PROJETO", "META_COMPRA"),
                        "status", enumProp("Status do projeto", "ATIVO", "PLANEJANDO", "PAUSADO", "CONCLUIDO"),
                        "observacao", prop("string", "Observação livre, opcional"),
                        "metricas", metricasArray()
                ),
                List.of("nome", "tipo", "status")
        );
    }

    private static Tool atualizarProjeto() {
        return tool(
                "atualizar_projeto",
                "Atualiza um projeto existente, incluindo suas métricas (substitui a lista inteira).",
                Map.of(
                        "id", prop("integer", "Id do projeto"),
                        "nome", prop("string", "Nome do projeto"),
                        "tipo", enumProp("Tipo do projeto", "RENDA_EXTRA", "PROJETO", "META_COMPRA"),
                        "status", enumProp("Status do projeto", "ATIVO", "PLANEJANDO", "PAUSADO", "CONCLUIDO"),
                        "observacao", prop("string", "Observação livre, opcional"),
                        "metricas", metricasArray()
                ),
                List.of("id", "nome", "tipo", "status")
        );
    }

    private static Tool excluirProjeto() {
        return tool(
                "excluir_projeto",
                "Exclui um projeto definitivamente.",
                Map.of("id", prop("integer", "Id do projeto")),
                List.of("id")
        );
    }

    private static Map<String, Object> metricasArray() {
        return Map.of(
                "type", "array",
                "description", "Lista de métricas livres do projeto, ex: {rotulo: 'Investido', valor: 'R$ 5.000'}",
                "items", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "rotulo", Map.of("type", "string", "description", "Nome da métrica"),
                                "valor", Map.of("type", "string", "description", "Valor da métrica, como texto livre")
                        ),
                        "required", List.of("rotulo", "valor")
                )
        );
    }

    // ---- helpers -----------------------------------------------------

    private static Map<String, Object> prop(String type, String description) {
        return Map.of("type", type, "description", description);
    }

    private static Map<String, Object> enumProp(String description, String... valores) {
        return Map.of("type", "string", "description", description, "enum", List.of(valores));
    }

    private static Tool tool(String name, String description, Map<String, Object> properties, List<String> required) {
        Tool.InputSchema.Properties.Builder propsBuilder = Tool.InputSchema.Properties.builder();
        properties.forEach((chave, valor) -> propsBuilder.putAdditionalProperty(chave, JsonValue.from(valor)));

        Tool.InputSchema.Builder schemaBuilder = Tool.InputSchema.builder().properties(propsBuilder.build());
        if (!required.isEmpty()) {
            schemaBuilder.required(required);
        }

        return Tool.builder()
                .name(name)
                .description(description)
                .inputSchema(schemaBuilder.build())
                .build();
    }
}
