package com.financeiro.despesas.config;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.Despesa;
import com.financeiro.despesas.domain.StatusDespesa;
import com.financeiro.despesas.domain.TipoDespesa;
import com.financeiro.despesas.repository.DespesaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Popula o banco com dados de exemplo (uma vez só, se estiver vazio), só
 * pra mostrar em desenvolvimento. Remover quando entrar uma base de
 * dados real.
 *
 * Agosto/2026 tem o mês completo (fixas + cartões, igual ao mockup
 * original). Setembro a dezembro/2026 replicam só as fixas, como
 * projeção dos meses seguintes — tudo pendente, já que ainda não
 * aconteceram.
 */
@Component
public class DespesaDataSeeder implements CommandLineRunner {

    private static final String MES_COMPLETO = "2026-08";
    private static final List<String> MESES_PROJETADOS = List.of("2026-09", "2026-10", "2026-11", "2026-12");

    private final DespesaRepository repository;

    public DespesaDataSeeder(DespesaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        List<Despesa> despesas = new ArrayList<>();
        despesas.addAll(fixasDoMes(MES_COMPLETO, true));
        despesas.addAll(cartoesDeAgosto());

        for (String mes : MESES_PROJETADOS) {
            despesas.addAll(fixasDoMes(mes, false));
        }

        repository.saveAll(despesas);
    }

    /**
     * As 13 fixas do mockup original. Em agosto usam o status real (mix de
     * pago/pendente); nos meses projetados ficam todas pendentes.
     */
    private List<Despesa> fixasDoMes(String mes, boolean statusReal) {
        StatusDespesa pago = statusReal ? StatusDespesa.PAGO : StatusDespesa.PENDENTE;
        StatusDespesa pendente = StatusDespesa.PENDENTE;

        return List.of(
                fixa(mes, "Água", null, "CLT", "À vista", "54.82", pago, TipoDespesa.CASA),
                fixa(mes, "Bujão de gás", null, "Cartão Pessoal", "À vista", "105.00", pendente, TipoDespesa.CASA),
                fixa(mes, "Corrida", null, "CLT", "À vista", "80.00", pago, TipoDespesa.PESSOAL),
                fixa(mes, "Diarista", null, "CLT", "À vista", "500.00", pago, TipoDespesa.CASA),
                fixa(mes, "Energia elétrica", "variação detectada", "CLT", "À vista", "526.52", pendente, TipoDespesa.CASA),
                fixa(mes, "Feira", "frango, não verdura", "CLT", "À vista", "240.00", pendente, TipoDespesa.CASA),
                fixa(mes, "Material", null, "CLT", "3x", "100.00", pendente, TipoDespesa.ALEATORIO),
                fixa(mes, "Moto — financiamento", null, "CLT", "À vista", "1390.00", pago, TipoDespesa.ALEATORIO),
                fixa(mes, "Natação", null, "CLT", "À vista", "160.00", pago, TipoDespesa.PESSOAL),
                fixa(mes, "Nutricionista", "opcional", "CLT", "À vista", "300.00", pendente, TipoDespesa.PESSOAL),
                fixa(mes, "Ração cachorro", null, "Cartão Pessoal", "À vista", "219.00", pago, TipoDespesa.CASA),
                fixa(mes, "Terreno Lucena", null, "CLT", "À vista", "720.00", pago, TipoDespesa.CASA),
                fixa(mes, "Verduras — José Alexandre", null, "CLT", "À vista", "200.00", pendente, TipoDespesa.CASA)
        );
    }

    private List<Despesa> cartoesDeAgosto() {
        return List.of(
                cartao("Carrefour", "4 parcelas restantes", "CLT", "4x", "777.00", StatusDespesa.PAGO, LocalDate.of(2026, 8, 5), TipoDespesa.ALEATORIO),
                cartao("Mercado Pago", "Cashback 3-5% · fatura variável", "CLT", "À vista", "0.00", StatusDespesa.PENDENTE, null, TipoDespesa.ALEATORIO),
                cartao("Nubank Business", "CLT R$3.053,00 + PJ R$2.747,00", "CLT + PJ", "À vista", "5800.00", StatusDespesa.PENDENTE, LocalDate.of(2026, 8, 10), TipoDespesa.ALEATORIO),
                cartao("Nubank Pessoal", "Fixo R$503,11", "CLT", "À vista", "2033.92", StatusDespesa.PAGO, LocalDate.of(2026, 8, 15), TipoDespesa.ALEATORIO)
        );
    }

    private Despesa fixa(String mes, String descricao, String observacao, String fonte, String parcelas,
                          String valor, StatusDespesa status, TipoDespesa tipo) {
        return Despesa.builder()
                .descricao(descricao)
                .observacao(observacao)
                .fonte(fonte)
                .parcelas(parcelas)
                .valor(new BigDecimal(valor))
                .status(status)
                .categoria(CategoriaDespesa.FIXA)
                .tipo(tipo)
                .mesReferencia(mes)
                // Mesma fixa em meses diferentes compartilha o vínculo (edição em cascata).
                .vinculoId(vinculoDaFixa(descricao))
                .build();
    }

    /** Vínculo determinístico por descrição — estável entre execuções do seeder. */
    private UUID vinculoDaFixa(String descricao) {
        return UUID.nameUUIDFromBytes(("fixa:" + descricao).getBytes(StandardCharsets.UTF_8));
    }

    private Despesa cartao(String descricao, String observacao, String fonte, String parcelas,
                            String valor, StatusDespesa status, LocalDate dataVencimento, TipoDespesa tipo) {
        return Despesa.builder()
                .descricao(descricao)
                .observacao(observacao)
                .fonte(fonte)
                .parcelas(parcelas)
                .valor(new BigDecimal(valor))
                .status(status)
                .categoria(CategoriaDespesa.CARTAO)
                .tipo(tipo)
                .mesReferencia(MES_COMPLETO)
                .dataVencimento(dataVencimento)
                .build();
    }
}
