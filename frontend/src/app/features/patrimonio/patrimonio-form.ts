import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MascaraMoedaDirective } from '../../shared/mascara-moeda.directive';
import { PatrimonioItem, PatrimonioItemPayload } from './patrimonio.model';

@Component({
  selector: 'app-patrimonio-form',
  imports: [ReactiveFormsModule, MascaraMoedaDirective],
  templateUrl: './patrimonio-form.html',
  styleUrl: './patrimonio-form.scss',
})
export class PatrimonioForm {
  private readonly fb = inject(FormBuilder);

  readonly item = input<PatrimonioItem | null>(null);

  readonly salvar = output<PatrimonioItemPayload>();
  readonly cancelar = output<void>();

  readonly titulo = computed(() => (this.item() ? 'Editar item' : 'Novo item de patrimônio'));
  readonly tentouSalvar = signal(false);

  readonly form = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    valorAtual: [0, [Validators.required, Validators.min(0)]],
    metaMensal: [0, [Validators.required, Validators.min(0)]],
    metaTotal: [0, Validators.min(0)],
  });

  constructor() {
    effect(() => {
      const atual = this.item();
      this.form.patchValue({
        nome: atual?.nome ?? '',
        valorAtual: atual?.valorAtual ?? 0,
        metaMensal: atual?.metaMensal ?? 0,
        metaTotal: atual?.metaTotal ?? 0,
      });
    });
  }

  onSubmit(): void {
    this.tentouSalvar.set(true);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valores = this.form.getRawValue();
    this.salvar.emit({
      nome: valores.nome,
      valorAtual: Number(valores.valorAtual),
      metaMensal: Number(valores.metaMensal),
      // 0 = "sem meta total definida" pra esse item.
      metaTotal: Number(valores.metaTotal) > 0 ? Number(valores.metaTotal) : null,
    });
  }
}
