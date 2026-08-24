package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.Despesa;
import com.financeiro.despesas.domain.StatusDespesa;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespesaResponse(
        Long id,
        String descricao,
        String observacao,
        String fonte,
        String parcelas,
        BigDecimal valor,
        StatusDespesa status,
        CategoriaDespesa categoria,
        String mesReferencia,
        LocalDate dataVencimento,
        boolean temNotaFiscal,
        String notaFiscalNome
) {
    public static DespesaResponse from(Despesa d) {
        return new DespesaResponse(
                d.getId(),
                d.getDescricao(),
                d.getObservacao(),
                d.getFonte(),
                d.getParcelas(),
                d.getValor(),
                d.getStatus(),
                d.getCategoria(),
                d.getMesReferencia(),
                d.getDataVencimento(),
                d.getNotaFiscalConteudo() != null,
                d.getNotaFiscalNome()
        );
    }
}
