package com.financeiro.despesas.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projeto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /** Ex: "Buggy", "VainoZap", "Impressora 3D", "Carro". */
    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoProjeto tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProjeto status;

    private String observacao;

    @ElementCollection
    @CollectionTable(name = "projeto_metrica", joinColumns = @JoinColumn(name = "projeto_id"))
    @OrderColumn(name = "ordem")
    @Builder.Default
    private List<ProjetoMetrica> metricas = new ArrayList<>();
}
