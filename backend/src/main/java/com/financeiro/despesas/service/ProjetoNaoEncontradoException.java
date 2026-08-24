package com.financeiro.despesas.service;

public class ProjetoNaoEncontradoException extends RuntimeException {
    public ProjetoNaoEncontradoException(Long id) {
        super("Projeto não encontrado: id=" + id);
    }
}
