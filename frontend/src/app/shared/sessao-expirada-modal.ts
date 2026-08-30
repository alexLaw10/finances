import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../features/auth/auth.service';

/**
 * Overlay que aparece quando o cookie de sessão expira no meio do uso.
 * Deixa o usuário restabelecer o acesso (re-login com a senha, sem sair da
 * tela) ou sair de vez.
 */
@Component({
  selector: 'app-sessao-expirada-modal',
  imports: [ReactiveFormsModule],
  templateUrl: './sessao-expirada-modal.html',
  styleUrl: './sessao-expirada-modal.scss',
})
export class SessaoExpiradaModal {
  private readonly fb = inject(FormBuilder);
  protected readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    senha: ['', Validators.required],
  });

  async restabelecer(): Promise<void> {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    this.erro.set(null);

    try {
      await this.authService.restabelecer(this.form.getRawValue().senha);
      this.form.reset();
      // Re-visita a rota atual pra refazer as chamadas que falharam com a
      // sessão morta, sem full reload (mantém o contexto já autenticado).
      const rotaAtual = this.router.url;
      await this.router.navigateByUrl('/', { skipLocationChange: true });
      await this.router.navigateByUrl(rotaAtual);
    } catch (erro) {
      this.erro.set(this.authService.mensagemDeErro(erro));
    } finally {
      this.enviando.set(false);
    }
  }

  async sair(): Promise<void> {
    this.enviando.set(true);
    try {
      await this.authService.encerrarSessaoExpirada();
    } finally {
      this.enviando.set(false);
      await this.router.navigateByUrl('/login');
    }
  }
}
