package com.financeiro.despesas.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record DividaRequest(
        @NotBlank(message = "nome é obrigatório")
        String nome,

        boolean comJuros,

        @NotNull(message = "valorTotal é obrigatório")
        @DecimalMin(value = "0.0", message = "valorTotal não pode ser negativo")
        BigDecimal valorTotal,

        @NotBlank(message = "fonte é obrigatória")
        String fonte,

        @Valid
        List<DividaParcelaDto> parcelas
) {
}
