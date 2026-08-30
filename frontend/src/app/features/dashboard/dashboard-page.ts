import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { OlhoToggle } from '../../shared/olho-toggle';
import { SeletorMes } from '../../shared/seletor-mes';
import { STATUS_LABEL } from '../despesas/despesa.model';
import { Divida } from '../dividas/divida.model';
import { DividaService } from '../dividas/divida.service';
import { PatrimonioForm } from '../patrimonio/patrimonio-form';
import { PatrimonioItem, PatrimonioItemPayload } from '../patrimonio/patrimonio.model';
import { PatrimonioService } from '../patrimonio/patrimonio.service';
import { STATUS_PROJETO_LABEL, TIPO_LABEL } from '../projetos/projeto.model';
import { ProjetoService } from '../projetos/projeto.service';
import { DashboardService } from './dashboard.service';

function mesAtual(): string {
  const hoje = new Date();
  const mes = String(hoje.getMonth() + 1).padStart(2, '0');
  return `${hoje.getFullYear()}-${mes}`;
}

@Component({
  selector: 'app-dashboard-page',
  imports: [CurrencyPipe, DatePipe, RouterLink, PatrimonioForm, OlhoToggle, SeletorMes],
  templateUrl: './dashboard-page.html',
  styleUrl: './dashboard-page.scss',
})
export class DashboardPage implements OnInit {
  private readonly service = inject(DashboardService);
  private readonly dividaService = inject(DividaService);
  private readonly projetoService = inject(ProjetoService);
  private readonly patrimonioService = inject(PatrimonioService);

  readonly statusLabel = STATUS_LABEL;
  readonly tipoProjetoLabel = TIPO_LABEL;
  readonly statusProjetoLabel = STATUS_PROJETO_LABEL;
  readonly mes = signal(mesAtual());

  readonly resumo = this.service.resumo;
  readonly carregando = this.service.carregando;
  readonly erro = this.service.erro;

  readonly dividas = this.dividaService.dividas;
  readonly carregandoDividas = this.dividaService.carregando;
  readonly erroDividas = this.dividaService.erro;

  readonly projetos = this.projetoService.projetos;
  readonly carregandoProjetos = this.projetoService.carregando;
  readonly erroProjetos = this.projetoService.erro;

  readonly emAtraso = computed(() => this.resumo()?.totalEmAtraso ?? 0);
  readonly temAtraso = computed(() => this.emAtraso() > 0);

  readonly totalDividas = computed(() =>
    this.dividas().reduce((soma, d) => soma + d.valorTotal, 0),
  );

  readonly dividasPorValor = computed(() =>
    [...this.dividas()].sort((a, b) => b.valorTotal - a.valorTotal),
  );

  /** Ids das dívidas com o valor visível — cada uma tem seu próprio olho, escondido por padrão. */
  readonly idsDividasVisiveis = signal<ReadonlySet<number>>(new Set());

  estaDividaVisivel(id: number): boolean {
    return this.idsDividasVisiveis().has(id);
  }

  alternarVisibilidadeDivida(id: number): void {
    const atual = new Set(this.idsDividasVisiveis());
    if (atual.has(id)) {
      atual.delete(id);
    } else {
      atual.add(id);
    }
    this.idsDividasVisiveis.set(atual);
  }

  /** Olho separado pro somatório — some não é "um item", tem visibilidade própria. */
  readonly totalDividasVisivel = signal(false);

  alternarVisibilidadeTotalDividas(): void {
    this.totalDividasVisivel.set(!this.totalDividasVisivel());
  }

  /** Dívida com o vencimento mais próximo entre as que ainda têm parcela pendente. */
  readonly proximaDivida = computed<{ divida: Divida; vencimento: string } | null>(() => {
    const candidatas = this.dividas()
      .filter((d) => d.proximoVencimento)
      .map((d) => ({ divida: d, vencimento: d.proximoVencimento as string }))
      .sort((a, b) => a.vencimento.localeCompare(b.vencimento));

    return candidatas[0] ?? null;
  });

  readonly projetosAtivos = computed(() => this.projetos().filter((p) => p.status === 'ATIVO'));

  readonly patrimonioItens = this.patrimonioService.itens;
  readonly carregandoPatrimonio = this.patrimonioService.carregando;
  readonly erroPatrimonio = this.patrimonioService.erro;

  readonly mostrarFormPatrimonio = signal(false);
  readonly patrimonioEmEdicao = signal<PatrimonioItem | null>(null);

  /** Fechado por padrão — valores de patrimônio (reserva/dólares/estudos) começam escondidos. */
  readonly valoresVisiveis = signal(false);

  ngOnInit(): void {
    this.recarregar();
  }

  recarregar(): void {
    void this.service.carregar(this.mes());
    void this.dividaService.carregar();
    void this.projetoService.carregar();
    void this.patrimonioService.carregar();
  }

  onMesChange(valor: string): void {
    this.mes.set(valor);
    this.recarregar();
  }

  alternarVisibilidade(): void {
    this.valoresVisiveis.set(!this.valoresVisiveis());
  }

  abrirNovoPatrimonio(): void {
    this.patrimonioEmEdicao.set(null);
    this.mostrarFormPatrimonio.set(true);
  }

  abrirEdicaoPatrimonio(item: PatrimonioItem): void {
    this.patrimonioEmEdicao.set(item);
    this.mostrarFormPatrimonio.set(true);
  }

  fecharFormPatrimonio(): void {
    this.mostrarFormPatrimonio.set(false);
    this.patrimonioEmEdicao.set(null);
  }

  async salvarPatrimonio(payload: PatrimonioItemPayload): Promise<void> {
    const editando = this.patrimonioEmEdicao();
    if (editando) {
      await this.patrimonioService.atualizar(editando.id, payload);
    } else {
      await this.patrimonioService.criar(payload);
    }
    this.fecharFormPatrimonio();
    void this.patrimonioService.carregar();
  }

  async excluirPatrimonio(item: PatrimonioItem): Promise<void> {
    const confirmou = confirm(`Excluir "${item.nome}"?`);
    if (!confirmou) {
      return;
    }
    await this.patrimonioService.excluir(item.id);
    void this.patrimonioService.carregar();
  }
}
