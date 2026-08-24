package com.financeiro.despesas.service;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.Despesa;
import com.financeiro.despesas.domain.Salarios;
import com.financeiro.despesas.domain.StatusDespesa;
import com.financeiro.despesas.repository.DespesaRepository;
import com.financeiro.despesas.repository.UsuarioRepository;
import com.financeiro.despesas.security.CurrentUserService;
import com.financeiro.despesas.web.dto.DespesaRequest;
import com.financeiro.despesas.web.dto.DespesaResponse;
import com.financeiro.despesas.web.dto.ResumoDespesasResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DespesaService {

    private final DespesaRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;

    public List<DespesaResponse> listar(String mesReferencia, StatusDespesa status, CategoriaDespesa categoria) {
        Long usuarioId = currentUserService.obterUsuarioId();
        List<Despesa> despesas;

        if (mesReferencia == null) {
            despesas = repository.findByUsuarioId(usuarioId);
        } else if (categoria != null && status != null) {
            despesas = repository.findByUsuarioIdAndMesReferenciaAndCategoriaAndStatus(
                    usuarioId, mesReferencia, categoria, status);
        } else if (categoria != null) {
            despesas = repository.findByUsuarioIdAndMesReferenciaAndCategoria(usuarioId, mesReferencia, categoria);
        } else if (status != null) {
            despesas = repository.findByUsuarioIdAndMesReferenciaAndStatus(usuarioId, mesReferencia, status);
        } else {
            despesas = repository.findByUsuarioIdAndMesReferencia(usuarioId, mesReferencia);
        }

        return despesas.stream()
                .sorted(Comparator.comparing(Despesa::getDescricao, String.CASE_INSENSITIVE_ORDER))
                .map(DespesaResponse::from)
                .toList();
    }

    public DespesaResponse buscarPorId(Long id) {
        return DespesaResponse.from(buscarEntidade(id));
    }

    /**
     * Agregados do mês pra Dashboard: totais por categoria/status e a lista
     * de itens que ainda precisam de atenção (pendentes primeiro, depois em
     * atraso, ordenados por vencimento).
     */
    public ResumoDespesasResponse resumir(String mesReferencia) {
        List<Despesa> despesas = repository.findByUsuarioIdAndMesReferencia(
                currentUserService.obterUsuarioId(), mesReferencia);

        BigDecimal totalFixas = somar(despesas, d -> d.getCategoria() == CategoriaDespesa.FIXA);
        BigDecimal totalCartoes = somar(despesas, d -> d.getCategoria() == CategoriaDespesa.CARTAO);
        BigDecimal totalPago = somar(despesas, d -> d.getStatus() == StatusDespesa.PAGO);
        BigDecimal totalPendente = somar(despesas, d -> d.getStatus() == StatusDespesa.PENDENTE);
        BigDecimal totalEmAtraso = somar(despesas, d -> d.getStatus() == StatusDespesa.EM_ATRASO);

        List<DespesaResponse> pendencias = despesas.stream()
                .filter(d -> d.getStatus() != StatusDespesa.PAGO)
                .sorted(Comparator
                        .comparing((Despesa d) -> d.getStatus() == StatusDespesa.EM_ATRASO ? 0 : 1)
                        .thenComparing(Despesa::getDataVencimento, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(DespesaResponse::from)
                .toList();

        // Soma TODAS as despesas do mês (fixas + cartões), independente da
        // fonte — é "o salário CLT cobre a conta inteira do mês?".
        BigDecimal gastoClt = totalFixas.add(totalCartoes);
        BigDecimal saldoClt = Salarios.CLT.subtract(gastoClt);

        return new ResumoDespesasResponse(
                mesReferencia,
                despesas.size(),
                totalFixas,
                totalCartoes,
                totalFixas.add(totalCartoes),
                totalPago,
                totalPendente,
                totalEmAtraso,
                pendencias,
                Salarios.CLT,
                Salarios.PJ,
                gastoClt,
                saldoClt
        );
    }

    private BigDecimal somar(List<Despesa> despesas, java.util.function.Predicate<Despesa> filtro) {
        return despesas.stream()
                .filter(filtro)
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public DespesaResponse criar(DespesaRequest request) {
        Despesa despesa = Despesa.builder()
                .usuario(usuarioRepository.getReferenceById(currentUserService.obterUsuarioId()))
                .descricao(request.descricao())
                .observacao(request.observacao())
                .fonte(request.fonte())
                .parcelas(request.parcelas())
                .valor(request.valor())
                .status(request.status())
                .categoria(request.categoria())
                .mesReferencia(request.mesReferencia())
                .dataVencimento(request.dataVencimento())
                .build();

        return DespesaResponse.from(repository.save(despesa));
    }

    @Transactional
    public DespesaResponse atualizar(Long id, DespesaRequest request) {
        Despesa despesa = buscarEntidade(id);

        despesa.setDescricao(request.descricao());
        despesa.setObservacao(request.observacao());
        despesa.setFonte(request.fonte());
        despesa.setParcelas(request.parcelas());
        despesa.setValor(request.valor());
        despesa.setStatus(request.status());
        despesa.setCategoria(request.categoria());
        despesa.setMesReferencia(request.mesReferencia());
        despesa.setDataVencimento(request.dataVencimento());

        return DespesaResponse.from(despesa);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    /** Troca só o status, sem precisar reenviar o resto do formulário. */
    @Transactional
    public DespesaResponse atualizarStatus(Long id, StatusDespesa status) {
        Despesa despesa = buscarEntidade(id);
        despesa.setStatus(status);
        return DespesaResponse.from(despesa);
    }

    @Transactional
    public DespesaResponse anexarNotaFiscal(Long id, String nomeArquivo, String contentType, byte[] conteudo) {
        Despesa despesa = buscarEntidade(id);
        despesa.setNotaFiscalNome(nomeArquivo);
        despesa.setNotaFiscalTipo(contentType);
        despesa.setNotaFiscalConteudo(conteudo);
        return DespesaResponse.from(despesa);
    }

    @Transactional
    public DespesaResponse removerNotaFiscal(Long id) {
        Despesa despesa = buscarEntidade(id);
        despesa.setNotaFiscalNome(null);
        despesa.setNotaFiscalTipo(null);
        despesa.setNotaFiscalConteudo(null);
        return DespesaResponse.from(despesa);
    }

    public Despesa buscarEntidadeComNotaFiscal(Long id) {
        Despesa despesa = buscarEntidade(id);
        if (despesa.getNotaFiscalConteudo() == null) {
            throw new NotaFiscalNaoEncontradaException(id);
        }
        return despesa;
    }

    private Despesa buscarEntidade(Long id) {
        return repository.findByIdAndUsuarioId(id, currentUserService.obterUsuarioId())
                .orElseThrow(() -> new DespesaNaoEncontradaException(id));
    }
}
