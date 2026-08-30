package com.financeiro.despesas.assistente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Pedido de revisão de um texto curto (nome/observação de uma despesa etc.).
 * {@code contexto} é opcional e só ajusta o tom do prompt: "descricao" ou
 * "observacao".
 */
public record RevisarTextoRequest(
        @NotBlank(message = "texto é obrigatório")
        @Size(max = 500, message = "texto muito longo (máx. 500 caracteres)")
        String texto,

        String contexto
) {
}
