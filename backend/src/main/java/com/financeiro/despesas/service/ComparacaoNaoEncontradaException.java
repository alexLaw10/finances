package com.financeiro.despesas.service;

public class ComparacaoNaoEncontradaException extends RuntimeException {
    public ComparacaoNaoEncontradaException(Long id) {
        super("Comparação não encontrada: id=" + id);
    }
}
