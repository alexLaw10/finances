package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.ProjetoMetrica;
import jakarta.validation.constraints.NotBlank;

public record ProjetoMetricaDto(
        @NotBlank(message = "rotulo é obrigatório") String rotulo,
        @NotBlank(message = "valor é obrigatório") String valor
) {
    public static ProjetoMetricaDto from(ProjetoMetrica metrica) {
        return new ProjetoMetricaDto(metrica.getRotulo(), metrica.getValor());
    }

    public ProjetoMetrica toEntity() {
        return new ProjetoMetrica(rotulo, valor);
    }
}
