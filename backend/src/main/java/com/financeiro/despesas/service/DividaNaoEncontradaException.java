package com.financeiro.despesas.service;

public class DividaNaoEncontradaException extends RuntimeException {
    public DividaNaoEncontradaException(Long id) {
        super("Dívida não encontrada: id=" + id);
    }
}
