package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.StatusProjeto;
import com.financeiro.despesas.domain.TipoProjeto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ProjetoRequest(
        @NotBlank(message = "nome é obrigatório")
        String nome,

        @NotNull(message = "tipo é obrigatório")
        TipoProjeto tipo,

        @NotNull(message = "status é obrigatório")
        StatusProjeto status,

        String observacao,

        @Valid
        List<ProjetoMetricaDto> metricas
) {
}
