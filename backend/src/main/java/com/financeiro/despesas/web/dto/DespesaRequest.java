package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.StatusDespesa;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespesaRequest(

        @NotBlank(message = "descricao é obrigatória")
        String descricao,

        String observacao,

        @NotBlank(message = "fonte é obrigatória")
        String fonte,

        @NotBlank(message = "parcelas é obrigatória")
        String parcelas,

        @NotNull(message = "valor é obrigatório")
        @DecimalMin(value = "0.0", inclusive = true, message = "valor não pode ser negativo")
        BigDecimal valor,

        @NotNull(message = "status é obrigatório")
        StatusDespesa status,

        @NotNull(message = "categoria é obrigatória")
        CategoriaDespesa categoria,

        @NotBlank
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "mesReferencia deve estar no formato yyyy-MM")
        String mesReferencia,

        LocalDate dataVencimento
) {
}
