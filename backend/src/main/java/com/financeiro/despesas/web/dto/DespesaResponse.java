package com.financeiro.despesas.web.dto;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.Despesa;
import com.financeiro.despesas.domain.StatusDespesa;
import com.financeiro.despesas.domain.TipoDespesa;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public record DespesaResponse(
        Long id,
        String descricao,
        String observacao,
        String fonte,
        String parcelas,
        BigDecimal valor,
        StatusDespesa status,
        CategoriaDespesa categoria,
        TipoDespesa tipo,
        String mesReferencia,
        LocalDate dataVencimento,
        UUID vinculoId,
        /** Id do cartão-fatura ao qual esta despesa pertence (null = despesa top-level). */
        Long cartaoPaiId,
        /** Só em despesas CARTAO top-level: os itens cadastrados dentro da fatura. */
        List<DespesaResponse> itens,
        /** Só em CARTAO: soma dos itens. */
        BigDecimal totalItens,
        /** Só em CARTAO: valor da fatura menos a soma dos itens (pode ser negativo). */
        BigDecimal restante,
        /** Só em CARTAO: frase pronta de reconciliação (fatura x itens). */
        String resumoCartao,
        boolean temNotaFiscal,
        String notaFiscalNome
) {
    /** Despesa simples (ou item de cartão) — sem detalhamento de itens. */
    public static DespesaResponse from(Despesa d) {
        return new DespesaResponse(
                d.getId(),
                d.getDescricao(),
                d.getObservacao(),
                d.getFonte(),
                d.getParcelas(),
                d.getValor(),
                d.getStatus(),
                d.getCategoria(),
                d.getTipo(),
                d.getMesReferencia(),
                d.getDataVencimento(),
                d.getVinculoId(),
                d.getCartaoPai() != null ? d.getCartaoPai().getId() : null,
                null,
                null,
                null,
                null,
                d.getNotaFiscalConteudo() != null,
                d.getNotaFiscalNome()
        );
    }

    /** Cartão-fatura com seus itens e a reconciliação. */
    public static DespesaResponse fromCartao(Despesa d, List<Despesa> itensDoCartao) {
        List<DespesaResponse> itens = itensDoCartao.stream().map(DespesaResponse::from).toList();
        BigDecimal totalItens = itensDoCartao.stream()
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal restante = d.getValor().subtract(totalItens);

        DespesaResponse base = from(d);
        return new DespesaResponse(
                base.id(), base.descricao(), base.observacao(), base.fonte(), base.parcelas(),
                base.valor(), base.status(), base.categoria(), base.tipo(), base.mesReferencia(),
                base.dataVencimento(), base.vinculoId(), base.cartaoPaiId(),
                itens, totalItens, restante, resumoCartao(d.getValor(), totalItens, itens.size()),
                base.temNotaFiscal(), base.notaFiscalNome()
        );
    }

    private static String resumoCartao(BigDecimal fatura, BigDecimal totalItens, int qtd) {
        NumberFormat brl = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
        int cmp = totalItens.compareTo(fatura);
        if (qtd == 0) {
            return "Nenhum item cadastrado ainda — a fatura é de " + brl.format(fatura) + ".";
        }
        if (cmp == 0) {
            return "Fatura toda cadastrada (" + brl.format(fatura) + ").";
        }
        if (cmp < 0) {
            BigDecimal falta = fatura.subtract(totalItens);
            return "Cadastrado " + brl.format(totalItens) + " de " + brl.format(fatura)
                    + " — falta cadastrar " + brl.format(falta) + ".";
        }
        BigDecimal excesso = totalItens.subtract(fatura);
        return "Itens cadastrados (" + brl.format(totalItens) + ") passam da fatura ("
                + brl.format(fatura) + ") em " + brl.format(excesso) + ".";
    }
}
