import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Comparacao, ComparacaoPayload } from './comparacao.model';

const API_URL = 'http://localhost:8080/api/comparacoes';

@Injectable({ providedIn: 'root' })
export class ComparacaoService {
  private readonly http = inject(HttpClient);

  private readonly _comparacoes = signal<Comparacao[]>([]);
  private readonly _carregando = signal(false);
  private readonly _erro = signal<string | null>(null);

  readonly comparacoes = this._comparacoes.asReadonly();
  readonly carregando = this._carregando.asReadonly();
  readonly erro = this._erro.asReadonly();

  async carregar(): Promise<void> {
    this._carregando.set(true);
    this._erro.set(null);

    try {
      const comparacoes = await firstValueFrom(this.http.get<Comparacao[]>(API_URL));
      this._comparacoes.set(comparacoes);
    } catch {
      this._erro.set('Não foi possível carregar os itens a comparar. A API está no ar em localhost:8080?');
    } finally {
      this._carregando.set(false);
    }
  }

  async criar(payload: ComparacaoPayload): Promise<void> {
    await firstValueFrom(this.http.post<Comparacao>(API_URL, payload));
  }

  async atualizar(id: number, payload: ComparacaoPayload): Promise<void> {
    await firstValueFrom(this.http.put<Comparacao>(`${API_URL}/${id}`, payload));
  }

  async excluir(id: number): Promise<void> {
    await firstValueFrom(this.http.delete<void>(`${API_URL}/${id}`));
  }

  /** Alterna o "comprado" de um item sem reenviar o bloco inteiro — usado no clique do checkbox. */
  async alternarComprado(id: number, indice: number, comprado: boolean): Promise<void> {
    const atualizada = await firstValueFrom(
      this.http.patch<Comparacao>(`${API_URL}/${id}/itens/${indice}/comprado`, { comprado }),
    );
    this._comparacoes.update((lista) => lista.map((c) => (c.id === id ? atualizada : c)));
  }
}
