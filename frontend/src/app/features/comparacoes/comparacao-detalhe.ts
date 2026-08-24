import { CurrencyPipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Comparacao, ItemComparacao } from './comparacao.model';

@Component({
  selector: 'app-comparacao-detalhe',
  imports: [CurrencyPipe],
  templateUrl: './comparacao-detalhe.html',
  styleUrl: './comparacao-detalhe.scss',
})
export class ComparacaoDetalhe {
  readonly comparacao = input.required<Comparacao>();

  readonly fechar = output<void>();
  readonly alternarItem = output<{ item: ItemComparacao; indice: number }>();
}
