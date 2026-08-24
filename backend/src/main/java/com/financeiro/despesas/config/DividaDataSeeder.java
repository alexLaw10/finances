package com.financeiro.despesas.config;

import com.financeiro.despesas.domain.Divida;
import com.financeiro.despesas.domain.DividaParcela;
import com.financeiro.despesas.repository.DividaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Popula o banco com as dívidas de exemplo, só pra o front ter
 * algo pra mostrar em desenvolvimento. Remover quando entrar uma base
 * de dados real.
 */
@Component
public class DividaDataSeeder implements CommandLineRunner {

    private final DividaRepository repository;

    public DividaDataSeeder(DividaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        Divida itau = Divida.builder()
                .nome("Itaú")
                .comJuros(true)
                .valorTotal(new BigDecimal("7908.00"))
                .fonte("PJ")
                .build();
        itau.getParcelas().add(new DividaParcela(LocalDate.of(2026, 8, 10), new BigDecimal("3954.00"), "PJ", false));
        itau.getParcelas().add(new DividaParcela(LocalDate.of(2026, 9, 10), new BigDecimal("3954.00"), "PJ", false));

        Divida irmao = Divida.builder()
                .nome("Irmão")
                .comJuros(false)
                .valorTotal(new BigDecimal("6000.00"))
                .fonte("PJ")
                .build();

        Divida rodolfo = Divida.builder()
                .nome("Rodolfo")
                .comJuros(false)
                .valorTotal(new BigDecimal("20000.00"))
                .fonte("PJ")
                .build();

        Divida moto = Divida.builder()
                .nome("Moto (financiamento)")
                .comJuros(true)
                .valorTotal(new BigDecimal("25000.00"))
                .fonte("CLT")
                .build();

        repository.saveAll(List.of(itau, irmao, rodolfo, moto));
    }
}
