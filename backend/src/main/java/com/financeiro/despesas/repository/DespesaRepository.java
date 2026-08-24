package com.financeiro.despesas.repository;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.Despesa;
import com.financeiro.despesas.domain.StatusDespesa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByUsuarioId(Long usuarioId);

    List<Despesa> findByUsuarioIdAndMesReferencia(Long usuarioId, String mesReferencia);

    List<Despesa> findByUsuarioIdAndMesReferenciaAndStatus(Long usuarioId, String mesReferencia, StatusDespesa status);

    List<Despesa> findByUsuarioIdAndMesReferenciaAndCategoria(
            Long usuarioId, String mesReferencia, CategoriaDespesa categoria);

    List<Despesa> findByUsuarioIdAndMesReferenciaAndCategoriaAndStatus(
            Long usuarioId, String mesReferencia, CategoriaDespesa categoria, StatusDespesa status);

    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);
}
