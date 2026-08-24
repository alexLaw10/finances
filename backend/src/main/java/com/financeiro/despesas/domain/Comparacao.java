package com.financeiro.despesas.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Um bloco de "itens a comparar", ex: "Moto CRF" — uma lista de peças/itens
 * que o usuário está de olho pra comprar, com preço, link e se já comprou.
 */
@Entity
@Table(name = "comparacao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comparacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /** Título do bloco, ex: "Moto CRF". */
    @Column(nullable = false)
    private String titulo;

    @Column(length = 500)
    private String observacao;

    @ElementCollection
    @CollectionTable(name = "comparacao_item", joinColumns = @JoinColumn(name = "comparacao_id"))
    @OrderColumn(name = "ordem")
    @Builder.Default
    private List<ItemComparacao> itens = new ArrayList<>();
}
