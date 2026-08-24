package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.Divida;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record DividaResponse(
        Long id,
        String nome,
        boolean comJuros,
        BigDecimal valorTotal,
        String fonte,
        List<DividaParcelaDto> parcelas,
        int parcelasPagas,
        int totalParcelas,
        LocalDate proximoVencimento
) {
    public static DividaResponse from(Divida d) {
        List<DividaParcelaDto> parcelas = d.getParcelas().stream().map(DividaParcelaDto::from).toList();

        int pagas = (int) parcelas.stream().filter(DividaParcelaDto::paga).count();

        LocalDate proximoVencimento = parcelas.stream()
                .filter(p -> !p.paga())
                .map(DividaParcelaDto::vencimento)
                .min(Comparator.naturalOrder())
                .orElse(null);

        return new DividaResponse(
                d.getId(),
                d.getNome(),
                d.isComJuros(),
                d.getValorTotal(),
                d.getFonte(),
                parcelas,
                pagas,
                parcelas.size(),
                proximoVencimento
        );
    }
}
