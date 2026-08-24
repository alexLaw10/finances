import { Component, ElementRef, effect, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AssistenteService } from './assistente.service';

@Component({
  selector: 'app-assistente-flutuante',
  imports: [FormsModule],
  templateUrl: './assistente-flutuante.html',
  styleUrl: './assistente-flutuante.scss',
})
export class AssistenteFlutuante {
  private readonly service = inject(AssistenteService);
  private readonly listaRef = viewChild<ElementRef<HTMLDivElement>>('lista');

  readonly mensagens = this.service.mensagens;
  readonly enviando = this.service.enviando;

  readonly aberto = signal(false);
  readonly rascunho = signal('');

  constructor() {
    // Rola pro fim sempre que chega mensagem nova ou o painel abre.
    effect(() => {
      this.mensagens();
      this.enviando();
      this.aberto();
      const el = this.listaRef()?.nativeElement;
      if (el) {
        queueMicrotask(() => (el.scrollTop = el.scrollHeight));
      }
    });
  }

  alternar(): void {
    this.aberto.update((v) => !v);
  }

  fechar(): void {
    this.aberto.set(false);
  }

  async enviar(): Promise<void> {
    const texto = this.rascunho();
    if (!texto.trim() || this.enviando()) {
      return;
    }
    this.rascunho.set('');
    await this.service.enviar(texto);
  }

  aoPressionarEnter(event: Event): void {
    event.preventDefault();
    void this.enviar();
  }
}
