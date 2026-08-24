import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../features/auth/auth.service';

/** Se uma chamada qualquer voltar 401 (cookie expirou/inválido), derruba a sessão local e manda pro login. */
export const authErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return next(req).pipe(
    catchError((erro: unknown) => {
      if (erro instanceof HttpErrorResponse && erro.status === 401 && !req.url.includes('/api/auth/')) {
        authService.limparSessaoLocal();
        void router.navigateByUrl('/login');
      }
      return throwError(() => erro);
    }),
  );
};
