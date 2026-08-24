import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Divida } from './divida.model';

@Component({
  selector: 'app-divida-detalhe',
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './divida-detalhe.html',
  styleUrl: './divida-detalhe.scss',
})
export class DividaDetalhe {
  readonly divida = input.required<Divida>();

  readonly fechar = output<void>();
}
