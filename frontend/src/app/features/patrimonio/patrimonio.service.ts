import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { PatrimonioItem, PatrimonioItemPayload } from './patrimonio.model';

const API_URL = 'http://localhost:8081/api/patrimonio';

@Injectable({ providedIn: 'root' })
export class PatrimonioService {
  private readonly http = inject(HttpClient);

  private readonly _itens = signal<PatrimonioItem[]>([]);
  private readonly _carregando = signal(false);
  private readonly _erro = signal<string | null>(null);

  readonly itens = this._itens.asReadonly();
  readonly carregando = this._carregando.asReadonly();
  readonly erro = this._erro.asReadonly();

  async carregar(): Promise<void> {
    this._carregando.set(true);
    this._erro.set(null);

    try {
      const itens = await firstValueFrom(this.http.get<PatrimonioItem[]>(API_URL));
      this._itens.set(itens);
    } catch {
      this._erro.set('Não foi possível carregar o patrimônio. A API está no ar em localhost:8081?');
    } finally {
      this._carregando.set(false);
    }
  }

  async criar(payload: PatrimonioItemPayload): Promise<void> {
    await firstValueFrom(this.http.post<PatrimonioItem>(API_URL, payload));
  }

  async atualizar(id: number, payload: PatrimonioItemPayload): Promise<void> {
    await firstValueFrom(this.http.put<PatrimonioItem>(`${API_URL}/${id}`, payload));
  }

  async excluir(id: number): Promise<void> {
    await firstValueFrom(this.http.delete<void>(`${API_URL}/${id}`));
  }
}
