import { Component, input, output } from '@angular/core';

/**
 * Botão de olho pra mostrar/ocultar um valor individual (ex: cada dívida
 * na Dashboard e na página de Dívidas). Estado fica com quem usa —
 * esse componente só é a UI do botão.
 */
@Component({
  selector: 'app-olho-toggle',
  templateUrl: './olho-toggle.html',
  styleUrl: './olho-toggle.scss',
})
export class OlhoToggle {
  readonly visivel = input.required<boolean>();
  readonly alternar = output<void>();
}
