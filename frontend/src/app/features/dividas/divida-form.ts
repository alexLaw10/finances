import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MascaraMoedaDirective } from '../../shared/mascara-moeda.directive';
import { Divida, DividaPayload } from './divida.model';

@Component({
  selector: 'app-divida-form',
  imports: [ReactiveFormsModule, MascaraMoedaDirective],
  templateUrl: './divida-form.html',
  styleUrl: './divida-form.scss',
})
export class DividaForm {
  private readonly fb = inject(FormBuilder);

  readonly divida = input<Divida | null>(null);

  readonly salvar = output<DividaPayload>();
  readonly cancelar = output<void>();

  readonly titulo = computed(() => (this.divida() ? 'Editar dívida' : 'Nova dívida'));

  readonly form = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    comJuros: [false],
    valorTotal: [0, [Validators.required, Validators.min(0)]],
    fonte: ['PJ', Validators.required],
    parcelas: this.fb.nonNullable.array<ReturnType<typeof this.novaParcela>>([]),
  });

  get parcelas() {
    return this.form.controls.parcelas;
  }

  constructor() {
    effect(() => {
      const atual = this.divida();

      this.parcelas.clear();
      (atual?.parcelas ?? []).forEach((p) =>
        this.parcelas.push(this.novaParcela(p.vencimento, p.valor, p.fonte, p.paga)),
      );

      this.form.patchValue({
        nome: atual?.nome ?? '',
        comJuros: atual?.comJuros ?? false,
        valorTotal: atual?.valorTotal ?? 0,
        fonte: atual?.fonte ?? 'PJ',
      });
    });
  }

  private novaParcela(vencimento = '', valor = 0, fonte = '', paga = false) {
    return this.fb.nonNullable.group({
      vencimento: [vencimento, Validators.required],
      valor: [valor, [Validators.required, Validators.min(0)]],
      fonte: [fonte, Validators.required],
      paga: [paga],
    });
  }

  adicionarParcela(): void {
    this.parcelas.push(this.novaParcela('', 0, this.form.controls.fonte.value));
  }

  removerParcela(indice: number): void {
    this.parcelas.removeAt(indice);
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
      nome: valores.nome,
      comJuros: valores.comJuros,
      valorTotal: Number(valores.valorTotal),
      fonte: valores.fonte,
      parcelas: valores.parcelas.map((p) => ({
        vencimento: p.vencimento,
        valor: Number(p.valor),
        fonte: p.fonte,
        paga: p.paga,
      })),
    });
  }
}
