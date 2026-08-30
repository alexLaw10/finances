import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import {
  CategoriaDespesa,
  Despesa,
  DespesaPayload,
  EscopoEdicao,
  StatusDespesa,
} from './despesa.model';

export interface FiltroDespesas {
  mes?: string;
  status?: StatusDespesa;
  categoria?: CategoriaDespesa;
}

const API_URL = 'http://localhost:8081/api/despesas';

@Injectable({ providedIn: 'root' })
export class DespesaService {
  private readonly http = inject(HttpClient);

  private readonly _despesas = signal<Despesa[]>([]);
  private readonly _carregando = signal(false);
  private readonly _erro = signal<string | null>(null);

  readonly despesas = this._despesas.asReadonly();
  readonly carregando = this._carregando.asReadonly();
  readonly erro = this._erro.asReadonly();

  async carregar(filtro: FiltroDespesas = {}): Promise<void> {
    this._carregando.set(true);
    this._erro.set(null);

    let params = new HttpParams();
    if (filtro.mes) params = params.set('mes', filtro.mes);
    if (filtro.status) params = params.set('status', filtro.status);
    if (filtro.categoria) params = params.set('categoria', filtro.categoria);

    try {
      const despesas = await firstValueFrom(this.http.get<Despesa[]>(API_URL, { params }));
      this._despesas.set(despesas);
    } catch {
      this._erro.set('Não foi possível carregar as despesas. A API está no ar em localhost:8081?');
    } finally {
      this._carregando.set(false);
    }
  }

  async criar(payload: DespesaPayload, repetirMeses = 1): Promise<void> {
    await firstValueFrom(this.http.post<Despesa>(API_URL, { ...payload, repetirMeses }));
  }

  async atualizar(
    id: number,
    payload: DespesaPayload,
    escopo: EscopoEdicao = 'ESTE',
  ): Promise<void> {
    const params = new HttpParams().set('escopo', escopo);
    await firstValueFrom(this.http.put<Despesa>(`${API_URL}/${id}`, payload, { params }));
  }

  async excluir(id: number): Promise<void> {
    await firstValueFrom(this.http.delete<void>(`${API_URL}/${id}`));
  }

  async atualizarStatus(id: number, status: StatusDespesa): Promise<void> {
    await firstValueFrom(this.http.patch<Despesa>(`${API_URL}/${id}/status`, { status }));
  }

  async anexarNotaFiscal(id: number, arquivo: File): Promise<void> {
    const formData = new FormData();
    formData.append('arquivo', arquivo);
    await firstValueFrom(this.http.post<Despesa>(`${API_URL}/${id}/nota-fiscal`, formData));
  }

  async removerNotaFiscal(id: number): Promise<void> {
    await firstValueFrom(this.http.delete<Despesa>(`${API_URL}/${id}/nota-fiscal`));
  }

  urlNotaFiscal(id: number): string {
    return `${API_URL}/${id}/nota-fiscal`;
  }
}
