package com.financeiro.despesas.config;

import com.financeiro.despesas.domain.PatrimonioItem;
import com.financeiro.despesas.repository.PatrimonioItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Popula o banco com as metas de patrimônio combinadas com o usuário em
 * 19/08/2026: ~15% do salário PJ (R$ 10.080,00), já que o CLT sozinho não
 * cobre as contas do mês corrente — a partir de setembro/2026 (mês em que
 * o saldo CLT volta a ficar positivo) esses valores passam a valer.
 * Remover quando entrar uma base de dados real.
 */
@Component
public class PatrimonioItemDataSeeder implements CommandLineRunner {

    private final PatrimonioItemRepository repository;

    public PatrimonioItemDataSeeder(PatrimonioItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.saveAll(List.of(
                PatrimonioItem.builder()
                        .nome("Reserva de emergência")
                        .valorAtual(BigDecimal.ZERO)
                        .metaMensal(new BigDecimal("800.00"))
                        // 6x as despesas fixas mensais (referência: set/2026, R$ 4.595,34/mês).
                        .metaTotal(new BigDecimal("27572.04"))
                        .build(),
                PatrimonioItem.builder()
                        .nome("Dólares")
                        .valorAtual(BigDecimal.ZERO)
                        .metaMensal(new BigDecimal("400.00"))
                        .build(),
                PatrimonioItem.builder()
                        .nome("Estudos")
                        .valorAtual(BigDecimal.ZERO)
                        .metaMensal(new BigDecimal("300.00"))
                        .build()
        ));
    }
}
