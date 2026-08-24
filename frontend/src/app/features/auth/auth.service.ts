import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Usuario } from './auth.model';

const API_URL = 'http://localhost:8080/api/auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly _usuario = signal<Usuario | null>(null);
  private readonly _carregandoSessao = signal(true);

  readonly usuario = this._usuario.asReadonly();
  readonly carregandoSessao = this._carregandoSessao.asReadonly();
  readonly estaAutenticado = computed(() => this._usuario() !== null);

  private readonly inicializacao: Promise<void>;

  constructor() {
    this.inicializacao = this.carregarSessao();
  }

  /** Rotas/guards aguardam essa promise antes de decidir redirecionar ou não pro login. */
  aguardarInicializacao(): Promise<void> {
    return this.inicializacao;
  }

  private async carregarSessao(): Promise<void> {
    try {
      const usuario = await firstValueFrom(this.http.get<Usuario>(`${API_URL}/me`));
      this._usuario.set(usuario);
    } catch {
      this._usuario.set(null);
    } finally {
      this._carregandoSessao.set(false);
    }
  }

  async login(email: string, senha: string): Promise<void> {
    const usuario = await firstValueFrom(this.http.post<Usuario>(`${API_URL}/login`, { email, senha }));
    this._usuario.set(usuario);
  }

  async registrar(nome: string, email: string, senha: string): Promise<void> {
    const usuario = await firstValueFrom(this.http.post<Usuario>(`${API_URL}/registrar`, { nome, email, senha }));
    this._usuario.set(usuario);
  }

  async logout(): Promise<void> {
    try {
      await firstValueFrom(this.http.post(`${API_URL}/logout`, {}));
    } finally {
      this._usuario.set(null);
    }
  }

  /** Usado pelo interceptor quando uma resposta 401 chega no meio da sessão (cookie expirou). */
  limparSessaoLocal(): void {
    this._usuario.set(null);
  }

  mensagemDeErro(erro: unknown): string {
    if (erro instanceof HttpErrorResponse && typeof erro.error?.mensagem === 'string') {
      return erro.error.mensagem;
    }
    return 'Não foi possível completar a operação. Tente novamente.';
  }
}
