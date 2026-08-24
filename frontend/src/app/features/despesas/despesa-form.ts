import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MascaraMoedaDirective } from '../../shared/mascara-moeda.directive';
import { CategoriaDespesa, Despesa, DespesaPayload, StatusDespesa } from './despesa.model';

@Component({
  selector: 'app-despesa-form',
  imports: [ReactiveFormsModule, MascaraMoedaDirective],
  templateUrl: './despesa-form.html',
  styleUrl: './despesa-form.scss',
})
export class DespesaForm {
  private readonly fb = inject(FormBuilder);

  readonly despesa = input<Despesa | null>(null);
  readonly mesPadrao = input<string>('');

  readonly salvar = output<DespesaPayload>();
  readonly cancelar = output<void>();

  readonly titulo = computed(() => (this.despesa() ? 'Editar despesa' : 'Nova despesa'));

  readonly form = this.fb.nonNullable.group({
    descricao: ['', Validators.required],
    observacao: [''],
    fonte: ['CLT', Validators.required],
    parcelas: ['À vista', Validators.required],
    valor: [0, [Validators.required, Validators.min(0)]],
    status: ['PENDENTE' as StatusDespesa, Validators.required],
    categoria: ['FIXA' as CategoriaDespesa, Validators.required],
    mesReferencia: ['', [Validators.required, Validators.pattern(/^\d{4}-(0[1-9]|1[0-2])$/)]],
    dataVencimento: [''],
  });

  constructor() {
    effect(() => {
      const atual = this.despesa();
      this.form.reset({
        descricao: atual?.descricao ?? '',
        observacao: atual?.observacao ?? '',
        fonte: atual?.fonte ?? 'CLT',
        parcelas: atual?.parcelas ?? 'À vista',
        valor: atual?.valor ?? 0,
        status: atual?.status ?? 'PENDENTE',
        categoria: atual?.categoria ?? 'FIXA',
        mesReferencia: atual?.mesReferencia ?? this.mesPadrao(),
        dataVencimento: atual?.dataVencimento ?? '',
      });
    });
  }

  readonly tentouSalvar = signal(false);

  onSubmit(): void {
    this.tentouSalvar.set(true);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valores = this.form.getRawValue();
    this.salvar.emit({
      descricao: valores.descricao,
      observacao: valores.observacao || null,
      fonte: valores.fonte,
      parcelas: valores.parcelas,
      valor: Number(valores.valor),
      status: valores.status,
      categoria: valores.categoria,
      mesReferencia: valores.mesReferencia,
      dataVencimento: valores.dataVencimento || null,
    });
  }
}
