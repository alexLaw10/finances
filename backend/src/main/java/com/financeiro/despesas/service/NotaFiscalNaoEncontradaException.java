package com.financeiro.despesas.service;

public class NotaFiscalNaoEncontradaException extends RuntimeException {
    public NotaFiscalNaoEncontradaException(Long despesaId) {
        super("Despesa " + despesaId + " não tem nota fiscal anexada");
    }
}
