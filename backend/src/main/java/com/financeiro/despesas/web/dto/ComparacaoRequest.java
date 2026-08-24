package com.financeiro.despesas.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record ComparacaoRequest(
        @NotBlank(message = "titulo é obrigatório")
        String titulo,

        String observacao,

        @Valid
        List<ItemComparacaoDto> itens
) {
}
