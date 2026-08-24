package com.financeiro.despesas.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "divida")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Divida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /** Credor, ex: "Itaú", "Irmão", "Rodolfo", "Moto (financiamento)". */
    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private boolean comJuros;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    /** Origem padrão do pagamento quando não há cronograma detalhado, ex: "PJ", "CLT". */
    @Column(nullable = false)
    private String fonte;

    @ElementCollection
    @CollectionTable(name = "divida_parcela", joinColumns = @JoinColumn(name = "divida_id"))
    @OrderColumn(name = "ordem")
    @Builder.Default
    private List<DividaParcela> parcelas = new ArrayList<>();
}
