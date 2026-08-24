package com.financeiro.despesas.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * De onde todo Service pega o id do usuário logado, pra filtrar os dados
 * dele — nunca confiamos num usuarioId vindo do corpo da requisição.
 */
@Service
public class CurrentUserService {

    public Long obterUsuarioId() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new UsuarioNaoAutenticadoException();
        }
        return (Long) autenticacao.getPrincipal();
    }
}
