import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './shared/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login-page').then((m) => m.LoginPage),
    canActivate: [guestGuard],
  },
  {
    path: 'registro',
    loadComponent: () => import('./features/auth/registro-page').then((m) => m.RegistroPage),
    canActivate: [guestGuard],
  },
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./features/dashboard/dashboard-page').then((m) => m.DashboardPage),
    canActivate: [authGuard],
  },
  {
    path: 'despesas',
    loadComponent: () =>
      import('./features/despesas/despesas-page').then((m) => m.DespesasPage),
    canActivate: [authGuard],
  },
  {
    path: 'projetos',
    loadComponent: () =>
      import('./features/projetos/projetos-page').then((m) => m.ProjetosPage),
    canActivate: [authGuard],
  },
  {
    path: 'dividas',
    loadComponent: () =>
      import('./features/dividas/dividas-page').then((m) => m.DividasPage),
    canActivate: [authGuard],
  },
  {
    path: 'comparacoes',
    loadComponent: () =>
      import('./features/comparacoes/comparacoes-page').then((m) => m.ComparacoesPage),
    canActivate: [authGuard],
  },
  { path: '**', redirectTo: 'dashboard' },
];
