import { Component, computed, input, output } from '@angular/core';

/**
 * Navegação de mês: setas ‹ › pra andar um mês por clique, e o campo no
 * meio ainda abre o date picker nativo pra saltos grandes. Um • aparece
 * quando você não está no mês atual pra voltar rápido.
 *
 * `mes` / `mesChange` no formato "yyyy-MM".
 */
@Component({
  selector: 'app-seletor-mes',
  templateUrl: './seletor-mes.html',
  styleUrl: './seletor-mes.scss',
})
export class SeletorMes {
  readonly mes = input.required<string>();
  readonly mesChange = output<string>();

  readonly ehMesAtual = computed(() => this.mes() === mesDeHoje());

  anterior(): void {
    this.mesChange.emit(this.desloca(-1));
  }

  proximo(): void {
    this.mesChange.emit(this.desloca(1));
  }

  irParaHoje(): void {
    this.mesChange.emit(mesDeHoje());
  }

  aoMudar(evento: Event): void {
    const valor = (evento.target as HTMLInputElement).value;
    if (valor) {
      this.mesChange.emit(valor);
    }
  }

  private desloca(delta: number): string {
    const [ano, mes] = this.mes().split('-').map(Number);
    const d = new Date(ano, mes - 1 + delta, 1);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
  }
}

function mesDeHoje(): string {
  const hoje = new Date();
  return `${hoje.getFullYear()}-${String(hoje.getMonth() + 1).padStart(2, '0')}`;
}
