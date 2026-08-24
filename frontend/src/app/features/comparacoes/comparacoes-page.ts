import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ComparacaoDetalhe } from './comparacao-detalhe';
import { ComparacaoForm } from './comparacao-form';
import { Comparacao, ComparacaoPayload, ItemComparacao } from './comparacao.model';
import { ComparacaoService } from './comparacao.service';

@Component({
  selector: 'app-comparacoes-page',
  imports: [CurrencyPipe, ComparacaoForm, ComparacaoDetalhe],
  templateUrl: './comparacoes-page.html',
  styleUrl: './comparacoes-page.scss',
})
export class ComparacoesPage implements OnInit {
  private readonly service = inject(ComparacaoService);

  readonly comparacoes = this.service.comparacoes;
  readonly carregando = this.service.carregando;
  readonly erro = this.service.erro;

  readonly mostrarForm = signal(false);
  readonly comparacaoEmEdicao = signal<Comparacao | null>(null);

  readonly detalheAbertoId = signal<number | null>(null);
  readonly comparacaoDetalhe = computed(() => {
    const id = this.detalheAbertoId();
    return id === null ? null : (this.comparacoes().find((c) => c.id === id) ?? null);
  });

  ngOnInit(): void {
    this.recarregar();
  }

  recarregar(): void {
    void this.service.carregar();
  }

  progresso(c: Comparacao): number {
    return c.quantidadeItens === 0 ? 0 : (c.quantidadeComprados / c.quantidadeItens) * 100;
  }

  abrirDetalhe(bloco: Comparacao): void {
    this.detalheAbertoId.set(bloco.id);
  }

  fecharDetalhe(): void {
    this.detalheAbertoId.set(null);
  }

  abrirNova(): void {
    this.comparacaoEmEdicao.set(null);
    this.mostrarForm.set(true);
  }

  abrirEdicao(comparacao: Comparacao): void {
    this.comparacaoEmEdicao.set(comparacao);
    this.mostrarForm.set(true);
  }

  fecharForm(): void {
    this.mostrarForm.set(false);
    this.comparacaoEmEdicao.set(null);
  }

  async salvar(payload: ComparacaoPayload): Promise<void> {
    const editando = this.comparacaoEmEdicao();
    if (editando) {
      await this.service.atualizar(editando.id, payload);
    } else {
      await this.service.criar(payload);
    }
    this.fecharForm();
    this.recarregar();
  }

  async excluir(comparacao: Comparacao): Promise<void> {
    const confirmou = confirm(`Excluir o bloco "${comparacao.titulo}"?`);
    if (!confirmou) {
      return;
    }
    await this.service.excluir(comparacao.id);
    this.recarregar();
  }

  async alternarComprado(comparacaoId: number, item: ItemComparacao, indice: number): Promise<void> {
    await this.service.alternarComprado(comparacaoId, indice, !item.comprado);
  }
}
