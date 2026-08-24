package com.financeiro.despesas.service;

import com.financeiro.despesas.domain.Projeto;
import com.financeiro.despesas.repository.ProjetoRepository;
import com.financeiro.despesas.repository.UsuarioRepository;
import com.financeiro.despesas.security.CurrentUserService;
import com.financeiro.despesas.web.dto.ProjetoMetricaDto;
import com.financeiro.despesas.web.dto.ProjetoRequest;
import com.financeiro.despesas.web.dto.ProjetoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjetoService {

    private final ProjetoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;

    public List<ProjetoResponse> listar() {
        return repository.findByUsuarioId(currentUserService.obterUsuarioId()).stream()
                .sorted(Comparator.comparing(Projeto::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(ProjetoResponse::from)
                .toList();
    }

    public ProjetoResponse buscarPorId(Long id) {
        return ProjetoResponse.from(buscarEntidade(id));
    }

    @Transactional
    public ProjetoResponse criar(ProjetoRequest request) {
        Projeto projeto = Projeto.builder()
                .usuario(usuarioRepository.getReferenceById(currentUserService.obterUsuarioId()))
                .nome(request.nome())
                .tipo(request.tipo())
                .status(request.status())
                .observacao(request.observacao())
                .build();

        aplicarMetricas(projeto, request.metricas());

        return ProjetoResponse.from(repository.save(projeto));
    }

    @Transactional
    public ProjetoResponse atualizar(Long id, ProjetoRequest request) {
        Projeto projeto = buscarEntidade(id);

        projeto.setNome(request.nome());
        projeto.setTipo(request.tipo());
        projeto.setStatus(request.status());
        projeto.setObservacao(request.observacao());

        aplicarMetricas(projeto, request.metricas());

        return ProjetoResponse.from(projeto);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    private void aplicarMetricas(Projeto projeto, List<ProjetoMetricaDto> metricas) {
        projeto.getMetricas().clear();
        if (metricas != null) {
            metricas.forEach(m -> projeto.getMetricas().add(m.toEntity()));
        }
    }

    private Projeto buscarEntidade(Long id) {
        return repository.findByIdAndUsuarioId(id, currentUserService.obterUsuarioId())
                .orElseThrow(() -> new ProjetoNaoEncontradoException(id));
    }
}
