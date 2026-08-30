import {
  Component,
  ElementRef,
  computed,
  effect,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AssistenteService } from './assistente.service';

const MAX_ARQUIVOS = 5;
const MAX_BYTES = 10 * 1024 * 1024;
const ACEITOS_RE = /\.(png|jpe?g|gif|webp|pdf|csv|txt)$/i;

@Component({
  selector: 'app-assistente-flutuante',
  imports: [FormsModule],
  templateUrl: './assistente-flutuante.html',
  styleUrl: './assistente-flutuante.scss',
})
export class AssistenteFlutuante {
  private readonly service = inject(AssistenteService);
  private readonly listaRef = viewChild<ElementRef<HTMLDivElement>>('lista');
  private readonly fileInput = viewChild<ElementRef<HTMLInputElement>>('fileInput');

  readonly mensagens = this.service.mensagens;
  readonly enviando = this.service.enviando;

  readonly aberto = signal(false);
  readonly rascunho = signal('');
  readonly arquivos = signal<File[]>([]);
  readonly avisoAnexo = signal<string | null>(null);
  readonly arrastando = signal(false);

  readonly podeEnviar = computed(
    () => !this.enviando() && (this.rascunho().trim().length > 0 || this.arquivos().length > 0),
  );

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
    if (!this.podeEnviar()) {
      return;
    }
    const texto = this.rascunho();
    const anexos = this.arquivos();
    this.rascunho.set('');
    this.arquivos.set([]);
    this.avisoAnexo.set(null);
    await this.service.enviar(texto, anexos);
  }

  aoPressionarEnter(event: Event): void {
    event.preventDefault();
    void this.enviar();
  }

  // --- anexos --------------------------------------------------------

  abrirSeletorArquivo(): void {
    this.fileInput()?.nativeElement.click();
  }

  aoEscolherArquivos(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.adicionar(input.files);
    input.value = '';
  }

  removerArquivo(indice: number): void {
    this.arquivos.update((atual) => atual.filter((_, i) => i !== indice));
  }

  aoArrastar(event: DragEvent): void {
    event.preventDefault();
    this.arrastando.set(true);
  }

  aoSairArrasto(event: DragEvent): void {
    event.preventDefault();
    this.arrastando.set(false);
  }

  aoSoltar(event: DragEvent): void {
    event.preventDefault();
    this.arrastando.set(false);
    this.adicionar(event.dataTransfer?.files ?? null);
  }

  aoColar(event: ClipboardEvent): void {
    const arquivos = Array.from(event.clipboardData?.files ?? []);
    if (arquivos.length > 0) {
      event.preventDefault();
      this.adicionar(arquivos);
    }
  }

  private adicionar(lista: FileList | File[] | null): void {
    if (!lista) {
      return;
    }
    const entrando = Array.from(lista);
    const rejeitados: string[] = [];
    const ok: File[] = [];

    for (const f of entrando) {
      if (!ACEITOS_RE.test(f.name)) {
        rejeitados.push(`${f.name} (tipo não aceito)`);
      } else if (f.size > MAX_BYTES) {
        rejeitados.push(`${f.name} (maior que 10 MB)`);
      } else {
        ok.push(f);
      }
    }

    let atual = [...this.arquivos(), ...ok];
    if (atual.length > MAX_ARQUIVOS) {
      rejeitados.push(`só ${MAX_ARQUIVOS} arquivos por mensagem`);
      atual = atual.slice(0, MAX_ARQUIVOS);
    }

    this.arquivos.set(atual);
    this.avisoAnexo.set(rejeitados.length ? `Ignorado: ${rejeitados.join(', ')}.` : null);
  }

  formatarTamanho(bytes: number): string {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${Math.round(bytes / 1024)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }
}
