package com.financeiro.despesas.service;

import com.financeiro.despesas.domain.Divida;
import com.financeiro.despesas.repository.DividaRepository;
import com.financeiro.despesas.repository.UsuarioRepository;
import com.financeiro.despesas.security.CurrentUserService;
import com.financeiro.despesas.web.dto.DividaParcelaDto;
import com.financeiro.despesas.web.dto.DividaRequest;
import com.financeiro.despesas.web.dto.DividaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DividaService {

    private final DividaRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;

    public List<DividaResponse> listar() {
        return repository.findByUsuarioId(currentUserService.obterUsuarioId()).stream()
                .sorted(Comparator.comparing(Divida::getValorTotal).reversed())
                .map(DividaResponse::from)
                .toList();
    }

    public DividaResponse buscarPorId(Long id) {
        return DividaResponse.from(buscarEntidade(id));
    }

    @Transactional
    public DividaResponse criar(DividaRequest request) {
        Divida divida = Divida.builder()
                .usuario(usuarioRepository.getReferenceById(currentUserService.obterUsuarioId()))
                .nome(request.nome())
                .comJuros(request.comJuros())
                .valorTotal(request.valorTotal())
                .fonte(request.fonte())
                .build();

        aplicarParcelas(divida, request.parcelas());

        return DividaResponse.from(repository.save(divida));
    }

    @Transactional
    public DividaResponse atualizar(Long id, DividaRequest request) {
        Divida divida = buscarEntidade(id);

        divida.setNome(request.nome());
        divida.setComJuros(request.comJuros());
        divida.setValorTotal(request.valorTotal());
        divida.setFonte(request.fonte());

        aplicarParcelas(divida, request.parcelas());

        return DividaResponse.from(divida);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    private void aplicarParcelas(Divida divida, List<DividaParcelaDto> parcelas) {
        divida.getParcelas().clear();
        if (parcelas != null) {
            parcelas.forEach(p -> divida.getParcelas().add(p.toEntity()));
        }
    }

    private Divida buscarEntidade(Long id) {
        return repository.findByIdAndUsuarioId(id, currentUserService.obterUsuarioId())
                .orElseThrow(() -> new DividaNaoEncontradaException(id));
    }
}
