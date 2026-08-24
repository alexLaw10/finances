import { HttpInterceptorFn } from '@angular/common/http';

/** Manda o cookie de autenticação em toda chamada pra API (origem diferente do front). */
export const credentialsInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req.clone({ withCredentials: true }));
};
