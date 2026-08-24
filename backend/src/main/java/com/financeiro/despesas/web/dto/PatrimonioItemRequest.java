package com.financeiro.despesas.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PatrimonioItemRequest(
        @NotBlank(message = "nome é obrigatório")
        String nome,

        @NotNull(message = "valorAtual é obrigatório")
        @DecimalMin(value = "0.0", message = "valorAtual não pode ser negativo")
        BigDecimal valorAtual,

        @NotNull(message = "metaMensal é obrigatória")
        @DecimalMin(value = "0.0", message = "metaMensal não pode ser negativa")
        BigDecimal metaMensal,

        /** Opcional — meta final, ex: 6x as despesas fixas mensais. */
        @DecimalMin(value = "0.0", message = "metaTotal não pode ser negativa")
        BigDecimal metaTotal
) {
}
