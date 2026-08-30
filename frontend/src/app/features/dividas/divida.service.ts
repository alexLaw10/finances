import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Divida, DividaPayload } from './divida.model';

const API_URL = 'http://localhost:8081/api/dividas';

@Injectable({ providedIn: 'root' })
export class DividaService {
  private readonly http = inject(HttpClient);

  private readonly _dividas = signal<Divida[]>([]);
  private readonly _carregando = signal(false);
  private readonly _erro = signal<string | null>(null);

  readonly dividas = this._dividas.asReadonly();
  readonly carregando = this._carregando.asReadonly();
  readonly erro = this._erro.asReadonly();

  async carregar(): Promise<void> {
    this._carregando.set(true);
    this._erro.set(null);

    try {
      const dividas = await firstValueFrom(this.http.get<Divida[]>(API_URL));
      this._dividas.set(dividas);
    } catch {
      this._erro.set('Não foi possível carregar as dívidas. A API está no ar em localhost:8081?');
    } finally {
      this._carregando.set(false);
    }
  }

  async criar(payload: DividaPayload): Promise<void> {
    await firstValueFrom(this.http.post<Divida>(API_URL, payload));
  }

  async atualizar(id: number, payload: DividaPayload): Promise<void> {
    await firstValueFrom(this.http.put<Divida>(`${API_URL}/${id}`, payload));
  }

  async excluir(id: number): Promise<void> {
    await firstValueFrom(this.http.delete<void>(`${API_URL}/${id}`));
  }
}
