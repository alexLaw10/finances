package com.financeiro.despesas.domain;

/**
 * Recorte adicional da despesa, transversal à {@link CategoriaDespesa}:
 * separa o gasto por finalidade (casa, pessoal) ou deixa no balaio
 * (aleatório) enquanto não foi classificado.
 */
public enum TipoDespesa {
    PESSOAL,
    CASA,
    ALEATORIO
}
