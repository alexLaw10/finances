package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.Projeto;
import com.financeiro.despesas.domain.StatusProjeto;
import com.financeiro.despesas.domain.TipoProjeto;

import java.util.List;

public record ProjetoResponse(
        Long id,
        String nome,
        TipoProjeto tipo,
        StatusProjeto status,
        String observacao,
        List<ProjetoMetricaDto> metricas
) {
    public static ProjetoResponse from(Projeto p) {
        return new ProjetoResponse(
                p.getId(),
                p.getNome(),
                p.getTipo(),
                p.getStatus(),
                p.getObservacao(),
                p.getMetricas().stream().map(ProjetoMetricaDto::from).toList()
        );
    }
}
