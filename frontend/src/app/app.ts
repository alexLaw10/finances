import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AssistenteFlutuante } from './features/assistente/assistente-flutuante';
import { AuthService } from './features/auth/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, AssistenteFlutuante],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  async sair(): Promise<void> {
    await this.authService.logout();
    await this.router.navigateByUrl('/login');
  }
}
