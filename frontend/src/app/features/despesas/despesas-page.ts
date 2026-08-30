import { CurrencyPipe, DatePipe, NgTemplateOutlet } from '@angular/common';
import {
  Component,
  computed,
  ElementRef,
  HostListener,
  inject,
  OnInit,
  signal,
  viewChild,
} from '@angular/core';
import { SeletorMes } from '../../shared/seletor-mes';
import { CartaoPaiRef, DespesaForm } from './despesa-form';
import {
  Despesa,
  DespesaSubmit,
  STATUS_LABEL,
  STATUS_OPCOES,
  StatusDespesa,
  TIPO_LABEL,
  TIPO_OPCOES,
  TipoDespesa,
} from './despesa.model';
import { DespesaService } from './despesa.service';

type FiltroStatus = 'TODOS' | StatusDespesa;

interface GrupoTipo {
  tipo: TipoDespesa;
  label: string;
  itens: Despesa[];
  total: number;
}

@Component({
  selector: 'app-despesas-page',
  imports: [CurrencyPipe, DatePipe, NgTemplateOutlet, DespesaForm, SeletorMes],
  templateUrl: './despesas-page.html',
  styleUrl: './despesas-page.scss',
})
export class DespesasPage implements OnInit {
  private readonly service = inject(DespesaService);

  readonly statusLabel = STATUS_LABEL;
  readonly statusOpcoes = STATUS_OPCOES;
  readonly tipoLabel = TIPO_LABEL;

  readonly mes = signal('2026-08');
  readonly filtroStatus = signal<FiltroStatus>('TODOS');

  readonly despesas = this.service.despesas;
  readonly carregando = this.service.carregando;
  readonly erro = this.service.erro;

  readonly mostrarForm = signal(false);
  readonly despesaEmEdicao = signal<Despesa | null>(null);
  /** Preenchido quando o form está abrindo pra criar um item dentro de uma fatura. */
  readonly cartaoPaiParaForm = signal<CartaoPaiRef | null>(null);

  /** Ids das faturas de cartão com o detalhamento aberto. */
  readonly cartoesExpandidos = signal<ReadonlySet<number>>(new Set());

  /** Linha (id da despesa) com o menu "···" aberto no momento; null = nenhum. */
  readonly openMenuId = signal<number | null>(null);

  /** Posição calculada do menu aberto — fixed, pra não ser cortado se a
   * tabela rolar de lado (importante no mobile, onde a tabela tem scroll
   * horizontal). */
  readonly menuPosition = signal<{ top: number; left: number } | null>(null);

  private readonly fileInput = viewChild<ElementRef<HTMLInputElement>>('fileInput');
  private despesaParaAnexar: Despesa | null = null;

  private readonly despesasFiltradas = computed(() => {
    const status = this.filtroStatus();
    const lista = this.despesas();
    return status === 'TODOS' ? lista : lista.filter((d) => d.status === status);
  });

  private readonly fixas = computed(() =>
    this.despesasFiltradas()
      .filter((d) => d.categoria === 'FIXA')
      .sort((a, b) => a.descricao.localeCompare(b.descricao, 'pt-BR')),
  );

  /** Fixas quebradas por tipo (Casa / Pessoal / Aleatório), cada grupo com
   * seu subtotal. Todos os tipos aparecem sempre, mesmo zerados. */
  readonly fixasPorTipo = computed<GrupoTipo[]>(() => {
    const fixas = this.fixas();
    return TIPO_OPCOES.map((tipo) => {
      const itens = fixas.filter((d) => d.tipo === tipo);
      return {
        tipo,
        label: this.tipoLabel[tipo],
        itens,
        total: itens.reduce((soma, d) => soma + d.valor, 0),
      };
    });
  });

  readonly totalFixas = computed(() =>
    this.fixas().reduce((soma, d) => soma + d.valor, 0),
  );

  readonly cartoes = computed(() =>
    this.despesasFiltradas()
      .filter((d) => d.categoria === 'CARTAO' && !d.cartaoPaiId)
      .sort((a, b) => a.descricao.localeCompare(b.descricao, 'pt-BR')),
  );

  readonly totalCartoes = computed(() =>
    this.cartoes().reduce((soma, d) => soma + d.valor, 0),
  );

  readonly totalMes = computed(() =>
    this.despesasFiltradas().reduce((soma, d) => soma + d.valor, 0),
  );

  ngOnInit(): void {
    this.recarregar();
  }

  recarregar(): void {
    void this.service.carregar({ mes: this.mes() });
  }

  onMesChange(valor: string): void {
    this.mes.set(valor);
    this.recarregar();
  }

  onFiltroStatusChange(status: FiltroStatus): void {
    this.filtroStatus.set(status);
  }

  abrirNova(): void {
    this.despesaEmEdicao.set(null);
    this.cartaoPaiParaForm.set(null);
    this.mostrarForm.set(true);
  }

  abrirEdicao(despesa: Despesa): void {
    this.fecharMenu();
    this.despesaEmEdicao.set(despesa);
    this.cartaoPaiParaForm.set(null);
    this.mostrarForm.set(true);
  }

  abrirNovoItemCartao(cartao: Despesa): void {
    this.despesaEmEdicao.set(null);
    this.cartaoPaiParaForm.set({
      id: cartao.id,
      nome: cartao.descricao,
      mes: cartao.mesReferencia,
    });
    this.mostrarForm.set(true);
  }

  fecharForm(): void {
    this.mostrarForm.set(false);
    this.despesaEmEdicao.set(null);
    this.cartaoPaiParaForm.set(null);
  }

  // --- expandir fatura de cartão ------------------------------------------

  estaExpandido(id: number): boolean {
    return this.cartoesExpandidos().has(id);
  }

  alternarCartao(id: number): void {
    const atual = new Set(this.cartoesExpandidos());
    atual.has(id) ? atual.delete(id) : atual.add(id);
    this.cartoesExpandidos.set(atual);
  }

  async salvar(evento: DespesaSubmit): Promise<void> {
    const editando = this.despesaEmEdicao();
    if (editando) {
      await this.service.atualizar(editando.id, evento.dados, evento.escopo);
    } else {
      await this.service.criar(evento.dados, evento.repetirMeses);
    }
    this.fecharForm();
    this.recarregar();
  }

  async excluir(despesa: Despesa): Promise<void> {
    this.fecharMenu();
    const confirmou = confirm(`Excluir "${despesa.descricao}"?`);
    if (!confirmou) {
      return;
    }
    await this.service.excluir(despesa.id);
    this.recarregar();
  }

  // --- menu "···" por linha -------------------------------------------------

  toggleMenu(despesa: Despesa, event: Event): void {
    event.stopPropagation();

    if (this.openMenuId() === despesa.id) {
      this.fecharMenu();
      return;
    }

    const botao = event.currentTarget as HTMLElement;
    const rect = botao.getBoundingClientRect();
    const larguraMenu = 200;
    const alturaMenuEstimada = 320;

    // Se não couber embaixo, abre pra cima em vez de vazar da tela.
    const cabeEmbaixo = rect.bottom + 4 + alturaMenuEstimada <= window.innerHeight;
    const top = cabeEmbaixo
      ? rect.bottom + 4
      : Math.max(8, rect.top - alturaMenuEstimada - 4);

    this.menuPosition.set({
      top,
      left: Math.max(8, Math.min(rect.right - larguraMenu, window.innerWidth - larguraMenu - 8)),
    });
    this.openMenuId.set(despesa.id);
  }

  fecharMenu(): void {
    this.openMenuId.set(null);
    this.menuPosition.set(null);
  }

  @HostListener('document:click')
  onClickFora(): void {
    this.fecharMenu();
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.fecharMenu();
  }

  // --- status rápido ----------------------------------------------------

  async alterarStatus(despesa: Despesa, status: StatusDespesa): Promise<void> {
    this.fecharMenu();
    if (status === despesa.status) {
      return;
    }
    await this.service.atualizarStatus(despesa.id, status);
    this.recarregar();
  }

  // --- nota fiscal --------------------------------------------------------

  abrirSeletorArquivo(despesa: Despesa): void {
    this.fecharMenu();
    this.despesaParaAnexar = despesa;
    this.fileInput()?.nativeElement.click();
  }

  async onArquivoSelecionado(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const arquivo = input.files?.[0] ?? null;
    const despesa = this.despesaParaAnexar;
    input.value = '';
    this.despesaParaAnexar = null;

    if (!arquivo || !despesa) {
      return;
    }

    await this.service.anexarNotaFiscal(despesa.id, arquivo);
    this.recarregar();
  }

  verNotaFiscal(despesa: Despesa): void {
    this.fecharMenu();
    window.open(this.service.urlNotaFiscal(despesa.id), '_blank');
  }

  async removerNotaFiscal(despesa: Despesa): Promise<void> {
    this.fecharMenu();
    await this.service.removerNotaFiscal(despesa.id);
    this.recarregar();
  }
}
