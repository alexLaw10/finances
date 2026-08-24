package com.financeiro.despesas.repository;

import com.financeiro.despesas.domain.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {
    List<Projeto> findByUsuarioId(Long usuarioId);
    Optional<Projeto> findByIdAndUsuarioId(Long id, Long usuarioId);
}
