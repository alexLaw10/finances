package com.financeiro.despesas.service;

import com.financeiro.despesas.domain.Comparacao;
import com.financeiro.despesas.repository.ComparacaoRepository;
import com.financeiro.despesas.repository.UsuarioRepository;
import com.financeiro.despesas.security.CurrentUserService;
import com.financeiro.despesas.web.dto.ComparacaoRequest;
import com.financeiro.despesas.web.dto.ComparacaoResponse;
import com.financeiro.despesas.web.dto.ItemComparacaoDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComparacaoService {

    private final ComparacaoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;

    public List<ComparacaoResponse> listar() {
        return repository.findByUsuarioId(currentUserService.obterUsuarioId()).stream()
                .map(ComparacaoResponse::from)
                .toList();
    }

    public ComparacaoResponse buscarPorId(Long id) {
        return ComparacaoResponse.from(buscarEntidade(id));
    }

    @Transactional
    public ComparacaoResponse criar(ComparacaoRequest request) {
        Comparacao comparacao = Comparacao.builder()
                .usuario(usuarioRepository.getReferenceById(currentUserService.obterUsuarioId()))
                .titulo(request.titulo())
                .observacao(request.observacao())
                .build();

        aplicarItens(comparacao, request.itens());

        return ComparacaoResponse.from(repository.save(comparacao));
    }

    @Transactional
    public ComparacaoResponse atualizar(Long id, ComparacaoRequest request) {
        Comparacao comparacao = buscarEntidade(id);

        comparacao.setTitulo(request.titulo());
        comparacao.setObservacao(request.observacao());

        aplicarItens(comparacao, request.itens());

        return ComparacaoResponse.from(comparacao);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    /** Alterna o "comprado" de um item pelo índice, sem precisar reenviar o bloco inteiro. */
    @Transactional
    public ComparacaoResponse alternarComprado(Long id, int indice, boolean comprado) {
        Comparacao comparacao = buscarEntidade(id);
        if (indice < 0 || indice >= comparacao.getItens().size()) {
            throw new IllegalArgumentException("Item inexistente no índice " + indice);
        }
        comparacao.getItens().get(indice).setComprado(comprado);
        return ComparacaoResponse.from(comparacao);
    }

    private void aplicarItens(Comparacao comparacao, List<ItemComparacaoDto> itens) {
        comparacao.getItens().clear();
        if (itens != null) {
            itens.forEach(i -> comparacao.getItens().add(i.toEntity()));
        }
    }

    private Comparacao buscarEntidade(Long id) {
        return repository.findByIdAndUsuarioId(id, currentUserService.obterUsuarioId())
                .orElseThrow(() -> new ComparacaoNaoEncontradaException(id));
    }
}
