import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ResumoDespesas } from './resumo.model';

const API_URL = 'http://localhost:8080/api/despesas/resumo';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly http = inject(HttpClient);

  private readonly _resumo = signal<ResumoDespesas | null>(null);
  private readonly _carregando = signal(false);
  private readonly _erro = signal<string | null>(null);

  readonly resumo = this._resumo.asReadonly();
  readonly carregando = this._carregando.asReadonly();
  readonly erro = this._erro.asReadonly();

  async carregar(mes: string): Promise<void> {
    this._carregando.set(true);
    this._erro.set(null);

    try {
      const params = new HttpParams().set('mes', mes);
      const resumo = await firstValueFrom(this.http.get<ResumoDespesas>(API_URL, { params }));
      this._resumo.set(resumo);
    } catch {
      this._erro.set('Não foi possível carregar o resumo. A API está no ar em localhost:8080?');
    } finally {
      this._carregando.set(false);
    }
  }
}
