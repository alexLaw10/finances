package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.Comparacao;

import java.math.BigDecimal;
import java.util.List;

public record ComparacaoResponse(
        Long id,
        String titulo,
        String observacao,
        List<ItemComparacaoDto> itens,
        int quantidadeItens,
        int quantidadeComprados,
        BigDecimal totalGeral,
        BigDecimal totalComprado,
        BigDecimal totalPendente
) {
    public static ComparacaoResponse from(Comparacao c) {
        List<ItemComparacaoDto> itens = c.getItens().stream().map(ItemComparacaoDto::from).toList();

        BigDecimal totalGeral = itens.stream()
                .map(ItemComparacaoDto::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalComprado = itens.stream()
                .filter(ItemComparacaoDto::comprado)
                .map(ItemComparacaoDto::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int comprados = (int) itens.stream().filter(ItemComparacaoDto::comprado).count();

        return new ComparacaoResponse(
                c.getId(),
                c.getTitulo(),
                c.getObservacao(),
                itens,
                itens.size(),
                comprados,
                totalGeral,
                totalComprado,
                totalGeral.subtract(totalComprado)
        );
    }
}
