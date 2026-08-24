package com.financeiro.despesas.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Um item de patrimônio/meta de guardar dinheiro, ex: "Reserva de
 * emergência" — quanto já tem guardado e quanto precisa guardar por mês.
 */
@Entity
@Table(name = "patrimonio_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatrimonioItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /** Nome do item, ex: "Reserva de emergência", "Dólares", "Estudos". */
    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorAtual;

    /** Quanto guardar por mês nesse item. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal metaMensal;

    /**
     * Meta total opcional, ex: reserva de emergência = 6x as despesas
     * fixas mensais. Nulo quando o item não tem uma meta final definida.
     */
    @Column(precision = 12, scale = 2)
    private BigDecimal metaTotal;
}
