package com.financeiro.despesas.repository;

import com.financeiro.despesas.domain.PatrimonioItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatrimonioItemRepository extends JpaRepository<PatrimonioItem, Long> {
    List<PatrimonioItem> findByUsuarioId(Long usuarioId);
    Optional<PatrimonioItem> findByIdAndUsuarioId(Long id, Long usuarioId);
}
