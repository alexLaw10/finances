import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MascaraMoedaDirective } from '../../shared/mascara-moeda.directive';
import { Comparacao, ComparacaoPayload } from './comparacao.model';

@Component({
  selector: 'app-comparacao-form',
  imports: [ReactiveFormsModule, MascaraMoedaDirective],
  templateUrl: './comparacao-form.html',
  styleUrl: './comparacao-form.scss',
})
export class ComparacaoForm {
  private readonly fb = inject(FormBuilder);

  readonly comparacao = input<Comparacao | null>(null);

  readonly salvar = output<ComparacaoPayload>();
  readonly cancelar = output<void>();

  readonly titulo = computed(() => (this.comparacao() ? 'Editar bloco' : 'Novo bloco'));

  readonly form = this.fb.nonNullable.group({
    titulo: ['', Validators.required],
    observacao: [''],
    itens: this.fb.nonNullable.array<ReturnType<typeof this.novoItem>>([]),
  });

  get itens() {
    return this.form.controls.itens;
  }

  constructor() {
    effect(() => {
      const atual = this.comparacao();

      this.itens.clear();
      (atual?.itens ?? []).forEach((i) => this.itens.push(this.novoItem(i.nome, i.valor, i.link ?? '', i.comprado)));

      this.form.patchValue({
        titulo: atual?.titulo ?? '',
        observacao: atual?.observacao ?? '',
      });
    });
  }

  private novoItem(nome = '', valor = 0, link = '', comprado = false) {
    return this.fb.nonNullable.group({
      nome: [nome, Validators.required],
      valor: [valor, [Validators.required, Validators.min(0)]],
      link: [link],
      comprado: [comprado],
    });
  }

  adicionarItem(): void {
    this.itens.push(this.novoItem());
  }

  removerItem(indice: number): void {
    this.itens.removeAt(indice);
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
      titulo: valores.titulo,
      observacao: valores.observacao || null,
      itens: valores.itens.map((i) => ({
        nome: i.nome,
        valor: Number(i.valor),
        link: i.link || null,
        comprado: i.comprado,
      })),
    });
  }
}
