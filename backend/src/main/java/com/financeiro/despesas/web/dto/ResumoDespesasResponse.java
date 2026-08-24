package com.financeiro.despesas.web.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Agregado usado pela Dashboard: totais do mês por categoria/status
 * e a lista de itens que ainda precisam de atenção (pendentes/em atraso).
 */
public record ResumoDespesasResponse(
        String mesReferencia,
        int quantidadeItens,
        BigDecimal totalFixas,
        BigDecimal totalCartoes,
        BigDecimal totalGeral,
        BigDecimal totalPago,
        BigDecimal totalPendente,
        BigDecimal totalEmAtraso,
        List<DespesaResponse> pendencias,
        BigDecimal salarioClt,
        BigDecimal salarioPj,
        BigDecimal gastoClt,
        BigDecimal saldoClt
) {
}
