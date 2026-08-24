package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.StatusDespesa;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "status é obrigatório") StatusDespesa status
) {
}
