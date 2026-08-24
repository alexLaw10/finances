package com.financeiro.despesas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Linha livre de rótulo/valor exibida no card do projeto, ex:
 * ("Participação", "30%"), ("Receita mensal", "Variável"), ("ROI", "—").
 * Cada tipo de projeto tem métricas diferentes, por isso é uma lista livre
 * em vez de colunas fixas.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoMetrica {

    @Column(nullable = false)
    private String rotulo;

    /** Texto livre: "30%", "R$250,00 (5x)", "Variável", "—"... */
    @Column(nullable = false)
    private String valor;
}
