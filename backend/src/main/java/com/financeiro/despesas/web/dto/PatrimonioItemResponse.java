package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.PatrimonioItem;
import com.financeiro.despesas.domain.Salarios;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record PatrimonioItemResponse(
        Long id,
        String nome,
        BigDecimal valorAtual,
        BigDecimal metaMensal,
        BigDecimal percentualDoSalarioClt,
        BigDecimal metaTotal,
        BigDecimal percentualMetaTotalAtingido
) {
    public static PatrimonioItemResponse from(PatrimonioItem item) {
        BigDecimal percentualClt = item.getMetaMensal()
                .divide(Salarios.CLT, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP);

        BigDecimal metaTotal = item.getMetaTotal();
        BigDecimal percentualMetaTotal = (metaTotal == null || metaTotal.signum() == 0)
                ? null
                : item.getValorAtual()
                        .divide(metaTotal, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(1, RoundingMode.HALF_UP);

        return new PatrimonioItemResponse(
                item.getId(),
                item.getNome(),
                item.getValorAtual(),
                item.getMetaMensal(),
                percentualClt,
                metaTotal,
                percentualMetaTotal
        );
    }
}
