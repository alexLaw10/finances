import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { OlhoToggle } from '../../shared/olho-toggle';
import { DividaDetalhe } from './divida-detalhe';
import { DividaForm } from './divida-form';
import { Divida, DividaPayload } from './divida.model';
import { DividaService } from './divida.service';

@Component({
  selector: 'app-dividas-page',
  imports: [CurrencyPipe, DividaForm, DividaDetalhe, OlhoToggle],
  templateUrl: './dividas-page.html',
  styleUrl: './dividas-page.scss',
})
export class DividasPage implements OnInit {
  private readonly service = inject(DividaService);

  readonly dividas = this.service.dividas;
  readonly carregando = this.service.carregando;
  readonly erro = this.service.erro;

  readonly mostrarForm = signal(false);
  readonly dividaEmEdicao = signal<Divida | null>(null);

  readonly detalheAbertoId = signal<number | null>(null);
  readonly dividaDetalhe = computed(() => {
    const id = this.detalheAbertoId();
    return id === null ? null : (this.dividas().find((d) => d.id === id) ?? null);
  });

  /** Ids das dívidas com o valor visível — cada uma tem seu próprio olho, escondido por padrão. */
  readonly idsVisiveis = signal<ReadonlySet<number>>(new Set());

  estaVisivel(id: number): boolean {
    return this.idsVisiveis().has(id);
  }

  alternarVisibilidade(id: number): void {
    const atual = new Set(this.idsVisiveis());
    if (atual.has(id)) {
      atual.delete(id);
    } else {
      atual.add(id);
    }
    this.idsVisiveis.set(atual);
  }

  ngOnInit(): void {
    this.recarregar();
  }

  recarregar(): void {
    void this.service.carregar();
  }

  progresso(d: Divida): number {
    return d.totalParcelas === 0 ? 0 : (d.parcelasPagas / d.totalParcelas) * 100;
  }

  progressoTexto(d: Divida): string {
    if (d.totalParcelas === 0) {
      return `Sem cronograma definido · fonte ${d.fonte}`;
    }
    if (d.parcelasPagas === 0) {
      return `Nenhuma parcela paga neste ciclo · fonte ${d.fonte}`;
    }
    return `${d.parcelasPagas} de ${d.totalParcelas} parcelas pagas`;
  }

  abrirDetalhe(divida: Divida): void {
    this.detalheAbertoId.set(divida.id);
  }

  fecharDetalhe(): void {
    this.detalheAbertoId.set(null);
  }

  abrirNova(): void {
    this.dividaEmEdicao.set(null);
    this.mostrarForm.set(true);
  }

  abrirEdicao(divida: Divida): void {
    this.dividaEmEdicao.set(divida);
    this.mostrarForm.set(true);
  }

  fecharForm(): void {
    this.mostrarForm.set(false);
    this.dividaEmEdicao.set(null);
  }

  async salvar(payload: DividaPayload): Promise<void> {
    const editando = this.dividaEmEdicao();
    if (editando) {
      await this.service.atualizar(editando.id, payload);
    } else {
      await this.service.criar(payload);
    }
    this.fecharForm();
    this.recarregar();
  }

  async excluir(divida: Divida): Promise<void> {
    const confirmou = confirm(`Excluir "${divida.nome}"?`);
    if (!confirmou) {
      return;
    }
    await this.service.excluir(divida.id);
    this.recarregar();
  }
}
