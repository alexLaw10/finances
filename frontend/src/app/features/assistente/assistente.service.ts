import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { MensagemChat } from './assistente.model';

const API_URL = 'http://localhost:8081/api/assistente';

interface ChatResponseDto {
  resposta: string;
}

@Injectable({ providedIn: 'root' })
export class AssistenteService {
  private readonly http = inject(HttpClient);

  // Uma sessão por carregamento de página - o backend guarda o histórico
  // em memória associado a esse id.
  private readonly sessionId = crypto.randomUUID();

  private readonly _mensagens = signal<MensagemChat[]>([]);
  private readonly _enviando = signal(false);

  readonly mensagens = this._mensagens.asReadonly();
  readonly enviando = this._enviando.asReadonly();

  async enviar(texto: string, arquivos: File[] = []): Promise<void> {
    const textoLimpo = texto.trim();
    if ((!textoLimpo && arquivos.length === 0) || this._enviando()) {
      return;
    }

    this._mensagens.update((atual) => [
      ...atual,
      {
        papel: 'usuario',
        texto: textoLimpo,
        anexos: arquivos.map((f) => ({ nome: f.name, tipo: f.type })),
      },
    ]);
    this._enviando.set(true);

    try {
      const form = new FormData();
      form.append('sessionId', this.sessionId);
      if (textoLimpo) {
        form.append('mensagem', textoLimpo);
      }
      for (const arquivo of arquivos) {
        form.append('arquivos', arquivo, arquivo.name);
      }

      const resposta = await firstValueFrom(
        this.http.post<ChatResponseDto>(`${API_URL}/chat`, form),
      );
      this._mensagens.update((atual) => [
        ...atual,
        { papel: 'assistente', texto: resposta.resposta },
      ]);
    } catch (erro) {
      this._mensagens.update((atual) => [
        ...atual,
        { papel: 'assistente', texto: this.mensagemDeErro(erro), erro: true },
      ]);
    } finally {
      this._enviando.set(false);
    }
  }

  /** Mostra a causa real vinda do backend (ex.: erro da Claude) em vez de um texto genérico. */
  private mensagemDeErro(erro: unknown): string {
    if (erro instanceof HttpErrorResponse) {
      const doBackend = erro.error?.mensagem;
      if (typeof doBackend === 'string' && doBackend.trim()) {
        return doBackend;
      }
      if (erro.status === 0) {
        return 'Não consegui falar com o assistente: o backend parece estar fora do ar.';
      }
    }
    return 'Não consegui falar com o assistente agora. Tenta de novo em instantes.';
  }
}
