package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.StatusDespesa;
import com.financeiro.despesas.domain.TipoDespesa;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

        @NotNull(message = "tipo é obrigatório")
        TipoDespesa tipo,

        @NotBlank
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "mesReferencia deve estar no formato yyyy-MM")
        String mesReferencia,

        LocalDate dataVencimento,

        /**
         * Só na criação: quantos meses consecutivos criar a partir de
         * mesReferencia (inclui o próprio). Null ou 1 = só um mês. Acima de 1,
         * as linhas nascem com um vínculo em comum (edição em cascata).
         */
        @Min(value = 1, message = "repetirMeses deve ser pelo menos 1")
        @Max(value = 120, message = "repetirMeses não pode passar de 120")
        Integer repetirMeses,

        /**
         * Se preenchido, a despesa é criada como item dentro da fatura desse
         * cartão (id de uma Despesa de categoria CARTAO). Ignora repetirMeses.
         */
        Long cartaoPaiId
) {
}
