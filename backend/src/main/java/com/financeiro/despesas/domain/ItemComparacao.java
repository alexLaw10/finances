package com.financeiro.despesas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Um item dentro de um bloco de comparação, ex: "Cavalete Descanso Lateral
 * Crf 230", R$ 66,21, link da loja, já comprado ou não.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemComparacao {

    @Column(nullable = false, length = 500)
    private String nome;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(length = 1000)
    private String link;

    @Column(nullable = false)
    private boolean comprado;
}
