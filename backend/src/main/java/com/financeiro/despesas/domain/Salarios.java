package com.financeiro.despesas.domain;

import java.math.BigDecimal;

/**
 * Renda fixa do usuário, compartilhada entre DespesaService (saldo CLT) e
 * PatrimonioItemService (% do salário que cada meta representa).
 *
 * TODO: temporário — sai daqui quando existir uma tela de perfil pra
 * cadastrar renda do usuário. Por enquanto é fixo.
 */
public final class Salarios {

    public static final BigDecimal CLT = new BigDecimal("11400.00");
    public static final BigDecimal PJ = new BigDecimal("10080.00");

    private Salarios() {
    }
}
