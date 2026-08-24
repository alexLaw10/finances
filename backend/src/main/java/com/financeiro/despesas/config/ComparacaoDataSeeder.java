package com.financeiro.despesas.config;

import com.financeiro.despesas.domain.Comparacao;
import com.financeiro.despesas.domain.ItemComparacao;
import com.financeiro.despesas.repository.ComparacaoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Popula o banco com o bloco de exemplo "Moto CRF" (peças pra montar a
 * moto), só pra o front ter algo real pra mostrar em desenvolvimento.
 * Remover quando entrar uma base de dados real.
 */
@Component
public class ComparacaoDataSeeder implements CommandLineRunner {

    private final ComparacaoRepository repository;

    public ComparacaoDataSeeder(ComparacaoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        Comparacao motoCrf = Comparacao.builder()
                .titulo("Moto CRF")
                .observacao("Peças pra montar a CRF 230")
                .build();

        motoCrf.getItens().addAll(List.of(
                item("Punho Interruptor Partida Lado Direito Crf 230", "22.21", true),
                item("Botão Interruptor Corta Corrente Mata Motor Honda Crf 230f", "24.35", true),
                item("Protetor De Quadro Chassi Avtec Crf 230 Resistente Honda", "36.80", false),
                item("Relé Partida Automático Crf 230 F 2007 A 2013 Maginetro", "38.24", false),
                item("Tampa Lateral Da Caixa De Bateria Crf230 Crf230f 2007 A 2020", "46.90", false),
                item("Chave Ignição Contato Moto Crf 230 2007 A 2019 Condor", "47.62", true),
                item("Cavalete Descanso Lateral Crf 230 Modelo Original Com Mola", "66.21", true),
                item("Kit Parafusos Fixação Carenagem Honda Crf 230 Crf 250 Prata", "78.99", true),
                item("Chicote Fiação Principal Honda Crf 230f 2007 2014", "93.00", true),
                item("Caixa Bateria Crf 230 Original Honda 50320kps900", "145.02", false),
                item("Guidão Alto Fat Bar Crf230 Crf 230 Crf250 Crf 250 Crf 450", "174.98", false),
                item("Amortecedor Traseiro Pro Link Crf 230 2007 2008 2009 A 2022", "224.97", false),
                item("Kit Transmissão Relação Tração Honda Crf 230 C/ Retentor Kmc", "255.00", false),
                item("Clown Combo Kit Parafusos Crf230 Chassi E Motor +220pcs A7si", "358.00", false),
                item("Kit Adaptação P/ Crf 230 2007 P/ Modelo 2018 - Tanque 7 Litros", "639.90", false)
        ));

        repository.save(motoCrf);
    }

    private ItemComparacao item(String nome, String valor, boolean comprado) {
        return new ItemComparacao(nome, new BigDecimal(valor), null, comprado);
    }
}
