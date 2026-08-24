package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.DividaParcela;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DividaParcelaDto(
        @NotNull(message = "vencimento é obrigatório") LocalDate vencimento,
        @NotNull(message = "valor é obrigatório")
        @DecimalMin(value = "0.0", message = "valor não pode ser negativo") BigDecimal valor,
        @NotBlank(message = "fonte é obrigatória") String fonte,
        boolean paga
) {
    public static DividaParcelaDto from(DividaParcela p) {
        return new DividaParcelaDto(p.getVencimento(), p.getValor(), p.getFonte(), p.isPaga());
    }

    public DividaParcela toEntity() {
        return new DividaParcela(vencimento, valor, fonte, paga);
    }
}
