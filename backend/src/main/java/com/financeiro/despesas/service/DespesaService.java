package com.financeiro.despesas.service;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.Despesa;
import com.financeiro.despesas.domain.EscopoEdicao;
import com.financeiro.despesas.domain.Salarios;
import com.financeiro.despesas.domain.StatusDespesa;
import com.financeiro.despesas.domain.TipoDespesa;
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
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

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
                .filter(d -> d.getCartaoPai() == null) // itens de cartão só aparecem dentro da fatura
                .sorted(Comparator.comparing(Despesa::getDescricao, String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponse)
                .toList();
    }

    public DespesaResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    /** Response enriquecida: se for CARTAO, embute os itens e a reconciliação. */
    private DespesaResponse toResponse(Despesa d) {
        if (d.getCategoria() == CategoriaDespesa.CARTAO && d.getCartaoPai() == null) {
            return DespesaResponse.fromCartao(d, carregarItens(d.getId()));
        }
        return DespesaResponse.from(d);
    }

    private List<Despesa> carregarItens(Long cartaoId) {
        return repository.findByUsuarioIdAndCartaoPaiIdOrderByIdAsc(
                currentUserService.obterUsuarioId(), cartaoId);
    }

    /**
     * Agregados do mês pra Dashboard: totais por categoria/status e a lista
     * de itens que ainda precisam de atenção (pendentes primeiro, depois em
     * atraso, ordenados por vencimento).
     */
    public ResumoDespesasResponse resumir(String mesReferencia) {
        List<Despesa> despesas = repository.findByUsuarioIdAndMesReferencia(
                        currentUserService.obterUsuarioId(), mesReferencia).stream()
                .filter(d -> d.getCartaoPai() == null) // itens de cartão não entram nos totais
                .toList();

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
        var usuario = usuarioRepository.getReferenceById(currentUserService.obterUsuarioId());
        TipoDespesa tipo = request.tipo() != null ? request.tipo() : TipoDespesa.ALEATORIO;
        Despesa cartaoPai = resolverCartaoPai(request.cartaoPaiId());

        // Item de cartão nunca vira série; despesa normal com repetirMeses > 1 sim.
        int meses = cartaoPai != null ? 1
                : (request.repetirMeses() != null ? request.repetirMeses() : 1);
        UUID vinculo = meses > 1 ? UUID.randomUUID() : null;
        YearMonth inicio = YearMonth.parse(request.mesReferencia());

        Despesa primeira = null;
        for (int i = 0; i < meses; i++) {
            YearMonth ym = inicio.plusMonths(i);
            Despesa despesa = Despesa.builder()
                    .usuario(usuario)
                    .descricao(request.descricao())
                    .observacao(request.observacao())
                    .fonte(request.fonte())
                    .parcelas(request.parcelas())
                    .valor(request.valor())
                    .status(request.status())
                    .categoria(request.categoria())
                    .tipo(tipo)
                    .vinculoId(vinculo)
                    .cartaoPai(cartaoPai)
                    .mesReferencia(ym.toString())
                    .dataVencimento(deslocarVencimento(request.dataVencimento(), i))
                    .build();
            Despesa salva = repository.save(despesa);
            if (i == 0) {
                primeira = salva;
            }
        }

        return toResponse(primeira);
    }

    /** Valida o cartão-pai: existe, é do usuário, é CARTAO e não é ele mesmo um item. */
    private Despesa resolverCartaoPai(Long cartaoPaiId) {
        if (cartaoPaiId == null) {
            return null;
        }
        Despesa cartao = buscarEntidade(cartaoPaiId);
        if (cartao.getCategoria() != CategoriaDespesa.CARTAO || cartao.getCartaoPai() != null) {
            throw new IllegalArgumentException("cartaoPaiId precisa ser uma fatura de cartão.");
        }
        return cartao;
    }

    /** Empurra o vencimento informado no 1º mês pros meses seguintes (mantém o dia). */
    private LocalDate deslocarVencimento(LocalDate base, int mesesAFrente) {
        return base == null ? null : base.plusMonths(mesesAFrente);
    }

    @Transactional
    public DespesaResponse atualizar(Long id, DespesaRequest request, EscopoEdicao escopo) {
        Despesa despesa = buscarEntidade(id);
        TipoDespesa tipo = request.tipo() != null ? request.tipo() : TipoDespesa.ALEATORIO;

        despesa.setDescricao(request.descricao());
        despesa.setObservacao(request.observacao());
        despesa.setFonte(request.fonte());
        despesa.setParcelas(request.parcelas());
        despesa.setValor(request.valor());
        despesa.setStatus(request.status());
        despesa.setCategoria(request.categoria());
        despesa.setTipo(tipo);
        despesa.setMesReferencia(request.mesReferencia());
        despesa.setDataVencimento(request.dataVencimento());

        // Cascateia qualquer despesa com vínculo — inclusive item de cartão que
        // foi replicado por vários meses (ex: assinatura).
        if (escopo != null && escopo != EscopoEdicao.ESTE && despesa.getVinculoId() != null) {
            aplicarEmCascata(despesa, request, tipo, escopo);
        }

        return toResponse(despesa);
    }

    /**
     * Replica os campos "de série" nas outras parcelas do mesmo vínculo.
     * O vencimento é replicado mantendo o DIA e ajustando o mês de cada irmã
     * (útil pra fatura de cartão, que vence sempre no mesmo dia). Não toca em
     * status, mês de referência nem no nº de parcelas — esses são de cada mês.
     */
    private void aplicarEmCascata(Despesa alvo, DespesaRequest request, TipoDespesa tipo, EscopoEdicao escopo) {
        List<Despesa> serie = repository.findByUsuarioIdAndVinculoId(
                currentUserService.obterUsuarioId(), alvo.getVinculoId());
        YearMonth mesAlvo = YearMonth.parse(alvo.getMesReferencia());

        for (Despesa irma : serie) {
            if (irma.getId().equals(alvo.getId())) {
                continue;
            }
            if (escopo == EscopoEdicao.ESTE_E_FUTUROS
                    && irma.getMesReferencia().compareTo(alvo.getMesReferencia()) < 0) {
                continue;
            }
            irma.setDescricao(request.descricao());
            irma.setObservacao(request.observacao());
            irma.setFonte(request.fonte());
            irma.setValor(request.valor());
            irma.setCategoria(request.categoria());
            irma.setTipo(tipo);
            irma.setDataVencimento(vencimentoDaIrma(request.dataVencimento(), mesAlvo, irma.getMesReferencia()));
        }
    }

    /**
     * Vencimento informado no mês editado, deslocado pro mês da irmã (mantém o
     * dia; {@code plusMonths} já ajusta pra meses mais curtos). Null limpa em
     * todas.
     */
    private LocalDate vencimentoDaIrma(LocalDate vencimentoAlvo, YearMonth mesAlvo, String mesIrma) {
        if (vencimentoAlvo == null) {
            return null;
        }
        long delta = ChronoUnit.MONTHS.between(mesAlvo, YearMonth.parse(mesIrma));
        return vencimentoAlvo.plusMonths(delta);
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
        return toResponse(despesa);
    }

    @Transactional
    public DespesaResponse anexarNotaFiscal(Long id, String nomeArquivo, String contentType, byte[] conteudo) {
        Despesa despesa = buscarEntidade(id);
        despesa.setNotaFiscalNome(nomeArquivo);
        despesa.setNotaFiscalTipo(contentType);
        despesa.setNotaFiscalConteudo(conteudo);
        return toResponse(despesa);
    }

    @Transactional
    public DespesaResponse removerNotaFiscal(Long id) {
        Despesa despesa = buscarEntidade(id);
        despesa.setNotaFiscalNome(null);
        despesa.setNotaFiscalTipo(null);
        despesa.setNotaFiscalConteudo(null);
        return toResponse(despesa);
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
