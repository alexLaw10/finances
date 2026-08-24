package com.financeiro.despesas.repository;

import com.financeiro.despesas.domain.Comparacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComparacaoRepository extends JpaRepository<Comparacao, Long> {
    List<Comparacao> findByUsuarioId(Long usuarioId);
    Optional<Comparacao> findByIdAndUsuarioId(Long id, Long usuarioId);
}
