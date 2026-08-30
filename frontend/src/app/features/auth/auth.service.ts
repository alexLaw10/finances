import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Usuario } from './auth.model';

const API_URL = 'http://localhost:8081/api/auth';
const CHAVE_ULTIMO_EMAIL = 'financas.ultimoEmail';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly _usuario = signal<Usuario | null>(null);
  private readonly _carregandoSessao = signal(true);

  /** Some quando o cookie expira/invalida no meio da navegação — dispara o modal de sessão expirada. */
  private readonly _sessaoExpirada = signal(false);

  /** Último e-mail que logou com sucesso — usado pra pré-preencher o "restabelecer". */
  private readonly _ultimoEmail = signal<string | null>(lerUltimoEmail());

  readonly usuario = this._usuario.asReadonly();
  readonly carregandoSessao = this._carregandoSessao.asReadonly();
  readonly estaAutenticado = computed(() => this._usuario() !== null);
  readonly sessaoExpirada = this._sessaoExpirada.asReadonly();
  readonly ultimoEmail = this._ultimoEmail.asReadonly();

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
      this.registrarSessao(usuario);
    } catch {
      this._usuario.set(null);
    } finally {
      this._carregandoSessao.set(false);
    }
  }

  async login(email: string, senha: string): Promise<void> {
    const usuario = await firstValueFrom(this.http.post<Usuario>(`${API_URL}/login`, { email, senha }));
    this.registrarSessao(usuario);
  }

  async registrar(nome: string, email: string, senha: string): Promise<void> {
    const usuario = await firstValueFrom(this.http.post<Usuario>(`${API_URL}/registrar`, { nome, email, senha }));
    this.registrarSessao(usuario);
  }

  async logout(): Promise<void> {
    try {
      await firstValueFrom(this.http.post(`${API_URL}/logout`, {}));
    } finally {
      this._usuario.set(null);
      this._sessaoExpirada.set(false);
    }
  }

  /** Usado pelo interceptor quando uma resposta 401 chega no meio da sessão (cookie expirou). */
  limparSessaoLocal(): void {
    this._usuario.set(null);
  }

  /**
   * Chamado pelo interceptor num 401 quando ainda havia sessão ativa: em vez
   * de jogar pro /login, levanta o modal "Tempo de sessão expirou". Mantém o
   * usuário na tela atual pra ele voltar pro mesmo lugar ao restabelecer.
   */
  sinalizarSessaoExpirada(): void {
    if (this._usuario() !== null) {
      this._sessaoExpirada.set(true);
    }
  }

  /** Botão "Restabelecer" do modal: re-loga com o último e-mail + a senha digitada. */
  async restabelecer(senha: string): Promise<void> {
    const email = this._ultimoEmail();
    if (!email) {
      throw new Error('Sessão anterior desconhecida — entre pela tela de login.');
    }
    await this.login(email, senha);
    this._sessaoExpirada.set(false);
  }

  /** Botão "Sair" do modal. */
  async encerrarSessaoExpirada(): Promise<void> {
    this._sessaoExpirada.set(false);
    await this.logout();
  }

  mensagemDeErro(erro: unknown): string {
    if (erro instanceof HttpErrorResponse && typeof erro.error?.mensagem === 'string') {
      return erro.error.mensagem;
    }
    if (erro instanceof Error && erro.message) {
      return erro.message;
    }
    return 'Não foi possível completar a operação. Tente novamente.';
  }

  private registrarSessao(usuario: Usuario): void {
    this._usuario.set(usuario);
    this._sessaoExpirada.set(false);
    this._ultimoEmail.set(usuario.email);
    gravarUltimoEmail(usuario.email);
  }
}

function lerUltimoEmail(): string | null {
  try {
    return localStorage.getItem(CHAVE_ULTIMO_EMAIL);
  } catch {
    return null;
  }
}

function gravarUltimoEmail(email: string): void {
  try {
    localStorage.setItem(CHAVE_ULTIMO_EMAIL, email);
  } catch {
    /* localStorage indisponível (aba privada etc.) — segue sem persistir. */
  }
}
