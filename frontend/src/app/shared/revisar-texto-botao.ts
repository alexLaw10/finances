import { Component, inject, input, signal } from '@angular/core';
import { FormControl } from '@angular/forms';
import { RevisorTextoService } from './revisor-texto.service';

type Estado = 'idle' | 'carregando' | 'sugerindo' | 'igual' | 'erro';

/**
 * Botão ✏️ que revisa o texto de um FormControl com a Claude e mostra a
 * sugestão pra aceitar ou descartar. Reutilizável em qualquer campo de
 * texto livre.
 */
@Component({
  selector: 'app-revisar-texto-botao',
  templateUrl: './revisar-texto-botao.html',
  styleUrl: './revisar-texto-botao.scss',
})
export class RevisarTextoBotao {
  private readonly revisor = inject(RevisorTextoService);

  readonly control = input.required<FormControl<string>>();
  readonly contexto = input<'descricao' | 'observacao'>();

  readonly estado = signal<Estado>('idle');
  readonly sugestao = signal<string | null>(null);
  readonly msgErro = signal('Não deu pra revisar agora.');

  /** Método (não computed): o valor do FormControl não é signal, precisa
   * reavaliar a cada ciclo de detecção. */
  temTexto(): boolean {
    return (this.control().value ?? '').trim().length > 0;
  }

  async revisar(): Promise<void> {
    const original = (this.control().value ?? '').trim();
    if (!original || this.estado() === 'carregando') {
      return;
    }

    this.estado.set('carregando');
    try {
      const sugerido = await this.revisor.revisar(original, this.contexto());
      if (!sugerido || sugerido === original) {
        this.estado.set('igual');
        setTimeout(() => this.estado() === 'igual' && this.estado.set('idle'), 2500);
      } else {
        this.sugestao.set(sugerido);
        this.estado.set('sugerindo');
      }
    } catch {
      this.estado.set('erro');
      setTimeout(() => this.estado() === 'erro' && this.estado.set('idle'), 3500);
    }
  }

  aplicar(): void {
    const nova = this.sugestao();
    if (nova != null) {
      this.control().setValue(nova);
      this.control().markAsDirty();
    }
    this.limpar();
  }

  limpar(): void {
    this.sugestao.set(null);
    this.estado.set('idle');
  }
}
