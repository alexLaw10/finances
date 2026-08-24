package com.financeiro.despesas.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "despesa")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Despesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /** Nome do item, ex: "Água", "Bujão de gás", "Fatura Nubank Business". */
    @Column(nullable = false)
    private String descricao;

    /** Observação livre, ex: "opcional", "variação detectada". */
    private String observacao;

    /** Origem do pagamento, ex: "CLT", "PJ", "Cartão Pessoal", "Nubank Business". */
    @Column(nullable = false)
    private String fonte;

    /** Ex: "À vista", "3x", "4x". */
    @Column(nullable = false)
    private String parcelas;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDespesa status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaDespesa categoria;

    /** Mês de referência no formato "yyyy-MM", ex: "2026-08". */
    @Column(nullable = false, length = 7)
    private String mesReferencia;

    /** Data de vencimento/pagamento, quando aplicável. */
    private LocalDate dataVencimento;

    /** Nome original do arquivo anexado, ex: "nota-agua-agosto.pdf". Null = sem anexo. */
    private String notaFiscalNome;

    /** Content-Type do arquivo anexado, ex: "application/pdf", "image/jpeg". */
    private String notaFiscalTipo;

    /** Bytes do arquivo. Guardado no próprio banco pra manter o setup simples (sem storage externo). */
    @Lob
    @Column(length = 10 * 1024 * 1024)
    private byte[] notaFiscalConteudo;
}
