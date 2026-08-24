import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { MensagemChat } from './assistente.model';

const API_URL = 'http://localhost:8080/api/assistente';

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

  async enviar(texto: string): Promise<void> {
    const textoLimpo = texto.trim();
    if (!textoLimpo || this._enviando()) {
      return;
    }

    this._mensagens.update((atual) => [...atual, { papel: 'usuario', texto: textoLimpo }]);
    this._enviando.set(true);

    try {
      const resposta = await firstValueFrom(
        this.http.post<ChatResponseDto>(`${API_URL}/chat`, {
          sessionId: this.sessionId,
          mensagem: textoLimpo,
        }),
      );
      this._mensagens.update((atual) => [
        ...atual,
        { papel: 'assistente', texto: resposta.resposta },
      ]);
    } catch {
      this._mensagens.update((atual) => [
        ...atual,
        {
          papel: 'assistente',
          texto:
            'Não consegui falar com o assistente agora. Verifique se o backend está no ar e se a ANTHROPIC_API_KEY está configurada.',
          erro: true,
        },
      ]);
    } finally {
      this._enviando.set(false);
    }
  }
}
