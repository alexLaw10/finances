import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../features/auth/auth.service';

/** Bloqueia rotas privadas se não houver sessão — aguarda o /me inicial resolver primeiro. */
export const authGuard: CanActivateFn = async () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  await authService.aguardarInicializacao();

  return authService.estaAutenticado() ? true : router.parseUrl('/login');
};

/** Pro login/registro: se já tiver sessão, não faz sentido mostrar o formulário de novo. */
export const guestGuard: CanActivateFn = async () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  await authService.aguardarInicializacao();

  return authService.estaAutenticado() ? router.parseUrl('/dashboard') : true;
};
