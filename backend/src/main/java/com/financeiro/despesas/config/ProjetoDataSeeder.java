package com.financeiro.despesas.config;

import com.financeiro.despesas.domain.Projeto;
import com.financeiro.despesas.domain.ProjetoMetrica;
import com.financeiro.despesas.domain.StatusProjeto;
import com.financeiro.despesas.domain.TipoProjeto;
import com.financeiro.despesas.repository.ProjetoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Popula o banco com os projetos de exemplo, só pra o front ter
 * algo pra mostrar em desenvolvimento. Remover quando entrar uma base
 * de dados real.
 */
@Component
public class ProjetoDataSeeder implements CommandLineRunner {

    private final ProjetoRepository repository;

    public ProjetoDataSeeder(ProjetoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.saveAll(List.of(
                projeto("Buggy", TipoProjeto.RENDA_EXTRA, StatusProjeto.ATIVO, null, List.of(
                        metrica("Participação", "30%"),
                        metrica("Receita mensal", "Variável"),
                        metrica("ROI", "—")
                )),
                projeto("VainoZap", TipoProjeto.PROJETO, StatusProjeto.ATIVO, null, List.of(
                        metrica("Clientes", "—"),
                        metrica("MRR", "—"),
                        metrica("Meta", "—")
                )),
                projeto("Impressora 3D", TipoProjeto.PROJETO, StatusProjeto.ATIVO, null, List.of(
                        metrica("Fixa mensal", "R$ 250,00 (5x)"),
                        metrica("Material", "R$ 100,00 (3x)"),
                        metrica("Uso", "—")
                )),
                projeto("Carro", TipoProjeto.META_COMPRA, StatusProjeto.PLANEJANDO, null, List.of(
                        metrica("Entrada", "—"),
                        metrica("Financiamento", "—"),
                        metrica("Meta", "—")
                ))
        ));
    }

    private Projeto projeto(String nome, TipoProjeto tipo, StatusProjeto status, String observacao,
                             List<ProjetoMetrica> metricas) {
        Projeto projeto = Projeto.builder()
                .nome(nome)
                .tipo(tipo)
                .status(status)
                .observacao(observacao)
                .build();
        projeto.getMetricas().addAll(metricas);
        return projeto;
    }

    private ProjetoMetrica metrica(String rotulo, String valor) {
        return new ProjetoMetrica(rotulo, valor);
    }
}
