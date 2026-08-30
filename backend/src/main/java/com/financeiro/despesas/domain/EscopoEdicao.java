package com.financeiro.despesas.domain;

/**
 * Alcance de uma edição de despesa que faz parte de uma série (vínculo):
 * só o mês editado, dele pra frente, ou todos os meses da série.
 */
public enum EscopoEdicao {
    ESTE,
    ESTE_E_FUTUROS,
    TODOS
}
