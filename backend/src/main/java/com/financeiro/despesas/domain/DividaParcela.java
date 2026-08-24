package com.financeiro.despesas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Uma parcela agendada de uma dívida, ex: vencimento 10/08/2026,
 * R$ 3.954,00, fonte PJ. Nem toda dívida tem cronograma definido —
 * a lista pode ficar vazia (ex: "Irmão", "Rodolfo" no mockup original).
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DividaParcela {

    @Column(nullable = false)
    private LocalDate vencimento;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private String fonte;

    @Column(nullable = false)
    private boolean paga;
}
