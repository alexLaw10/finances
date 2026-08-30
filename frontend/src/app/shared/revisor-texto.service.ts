import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

const API_URL = 'http://localhost:8081/api/assistente/revisar-texto';

interface RevisarTextoResposta {
  original: string;
  sugerido: string;
}

/** "Melhorar texto" — manda um texto curto pra Claude e recebe a versão revisada. */
@Injectable({ providedIn: 'root' })
export class RevisorTextoService {
  private readonly http = inject(HttpClient);

  async revisar(texto: string, contexto?: 'descricao' | 'observacao'): Promise<string> {
    const resposta = await firstValueFrom(
      this.http.post<RevisarTextoResposta>(API_URL, { texto, contexto: contexto ?? null }),
    );
    return resposta.sugerido;
  }
}
