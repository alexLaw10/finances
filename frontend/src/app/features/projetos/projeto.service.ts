import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Projeto, ProjetoPayload } from './projeto.model';

const API_URL = 'http://localhost:8081/api/projetos';

@Injectable({ providedIn: 'root' })
export class ProjetoService {
  private readonly http = inject(HttpClient);

  private readonly _projetos = signal<Projeto[]>([]);
  private readonly _carregando = signal(false);
  private readonly _erro = signal<string | null>(null);

  readonly projetos = this._projetos.asReadonly();
  readonly carregando = this._carregando.asReadonly();
  readonly erro = this._erro.asReadonly();

  async carregar(): Promise<void> {
    this._carregando.set(true);
    this._erro.set(null);

    try {
      const projetos = await firstValueFrom(this.http.get<Projeto[]>(API_URL));
      this._projetos.set(projetos);
    } catch {
      this._erro.set('Não foi possível carregar os projetos. A API está no ar em localhost:8081?');
    } finally {
      this._carregando.set(false);
    }
  }

  async criar(payload: ProjetoPayload): Promise<void> {
    await firstValueFrom(this.http.post<Projeto>(API_URL, payload));
  }

  async atualizar(id: number, payload: ProjetoPayload): Promise<void> {
    await firstValueFrom(this.http.put<Projeto>(`${API_URL}/${id}`, payload));
  }

  async excluir(id: number): Promise<void> {
    await firstValueFrom(this.http.delete<void>(`${API_URL}/${id}`));
  }
}
