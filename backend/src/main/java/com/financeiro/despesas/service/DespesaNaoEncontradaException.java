package com.financeiro.despesas.service;

public class DespesaNaoEncontradaException extends RuntimeException {
    public DespesaNaoEncontradaException(Long id) {
        super("Despesa não encontrada: id=" + id);
    }
}
