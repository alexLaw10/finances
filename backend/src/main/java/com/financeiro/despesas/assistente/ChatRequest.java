package com.financeiro.despesas.assistente;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank(message = "sessionId é obrigatório") String sessionId,
        @NotBlank(message = "mensagem é obrigatória") String mensagem
) {
}
