package com.financeiro.despesas.service;

public class PatrimonioItemNaoEncontradoException extends RuntimeException {
    public PatrimonioItemNaoEncontradoException(Long id) {
        super("Item de patrimônio não encontrado: id=" + id);
    }
}
