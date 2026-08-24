package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.ItemComparacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ItemComparacaoDto(
        @NotBlank(message = "nome é obrigatório") String nome,
        @NotNull(message = "valor é obrigatório")
        @DecimalMin(value = "0.0", message = "valor não pode ser negativo") BigDecimal valor,
        String link,
        boolean comprado
) {
    public static ItemComparacaoDto from(ItemComparacao i) {
        return new ItemComparacaoDto(i.getNome(), i.getValor(), i.getLink(), i.isComprado());
    }

    public ItemComparacao toEntity() {
        return new ItemComparacao(nome, valor, link, comprado);
    }
}
