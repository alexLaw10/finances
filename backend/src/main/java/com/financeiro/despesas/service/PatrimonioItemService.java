package com.financeiro.despesas.service;

import com.financeiro.despesas.domain.PatrimonioItem;
import com.financeiro.despesas.repository.PatrimonioItemRepository;
import com.financeiro.despesas.repository.UsuarioRepository;
import com.financeiro.despesas.security.CurrentUserService;
import com.financeiro.despesas.web.dto.PatrimonioItemRequest;
import com.financeiro.despesas.web.dto.PatrimonioItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatrimonioItemService {

    private final PatrimonioItemRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;

    public List<PatrimonioItemResponse> listar() {
        return repository.findByUsuarioId(currentUserService.obterUsuarioId()).stream()
                .map(PatrimonioItemResponse::from)
                .toList();
    }

    public PatrimonioItemResponse buscarPorId(Long id) {
        return PatrimonioItemResponse.from(buscarEntidade(id));
    }

    @Transactional
    public PatrimonioItemResponse criar(PatrimonioItemRequest request) {
        PatrimonioItem item = PatrimonioItem.builder()
                .usuario(usuarioRepository.getReferenceById(currentUserService.obterUsuarioId()))
                .nome(request.nome())
                .valorAtual(request.valorAtual())
                .metaMensal(request.metaMensal())
                .metaTotal(request.metaTotal())
                .build();

        return PatrimonioItemResponse.from(repository.save(item));
    }

    @Transactional
    public PatrimonioItemResponse atualizar(Long id, PatrimonioItemRequest request) {
        PatrimonioItem item = buscarEntidade(id);

        item.setNome(request.nome());
        item.setValorAtual(request.valorAtual());
        item.setMetaMensal(request.metaMensal());
        item.setMetaTotal(request.metaTotal());

        return PatrimonioItemResponse.from(item);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    private PatrimonioItem buscarEntidade(Long id) {
        return repository.findByIdAndUsuarioId(id, currentUserService.obterUsuarioId())
                .orElseThrow(() -> new PatrimonioItemNaoEncontradoException(id));
    }
}
