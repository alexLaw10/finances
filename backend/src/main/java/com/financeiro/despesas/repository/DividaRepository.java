package com.financeiro.despesas.repository;

import com.financeiro.despesas.domain.Divida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DividaRepository extends JpaRepository<Divida, Long> {
    List<Divida> findByUsuarioId(Long usuarioId);
    Optional<Divida> findByIdAndUsuarioId(Long id, Long usuarioId);
}
