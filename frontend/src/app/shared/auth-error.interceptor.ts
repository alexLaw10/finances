import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject, Injector } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../features/auth/auth.service';

/**
 * 401 numa chamada qualquer (cookie expirou/inválido):
 * - se ainda havia sessão ativa, levanta o modal "Tempo de sessão expirou"
 *   (o usuário decide restabelecer ou sair) e mantém a tela atual;
 * - se não havia sessão, só garante o redirect pro login.
 *
 * `AuthService`/`Router` são resolvidos preguiçosamente dentro do catchError
 * (via Injector) — injetá-los no topo cria dependência circular
 * AuthService → HttpClient → este interceptor → AuthService, que quebra o
 * `/me` inicial do bootstrap (NG0200) e derruba a sessão a cada reload.
 */
export const authErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const injector = inject(Injector);

  return next(req).pipe(
    catchError((erro: unknown) => {
      const naoAutenticado =
        erro instanceof HttpErrorResponse && erro.status === 401 && !req.url.includes('/api/auth/');

      if (naoAutenticado) {
        const authService = injector.get(AuthService);
        if (authService.estaAutenticado()) {
          authService.sinalizarSessaoExpirada();
        } else {
          authService.limparSessaoLocal();
          void injector.get(Router).navigateByUrl('/login');
        }
      }

      return throwError(() => erro);
    }),
  );
};
