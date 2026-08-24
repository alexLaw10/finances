import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Projeto, ProjetoPayload, StatusProjeto, TipoProjeto } from './projeto.model';

@Component({
  selector: 'app-projeto-form',
  imports: [ReactiveFormsModule],
  templateUrl: './projeto-form.html',
  styleUrl: './projeto-form.scss',
})
export class ProjetoForm {
  private readonly fb = inject(FormBuilder);

  readonly projeto = input<Projeto | null>(null);

  readonly salvar = output<ProjetoPayload>();
  readonly cancelar = output<void>();

  readonly titulo = computed(() => (this.projeto() ? 'Editar projeto' : 'Novo projeto'));

  readonly form = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    tipo: ['PROJETO' as TipoProjeto, Validators.required],
    status: ['ATIVO' as StatusProjeto, Validators.required],
    observacao: [''],
    metricas: this.fb.nonNullable.array<ReturnType<typeof this.novaMetrica>>([]),
  });

  get metricas() {
    return this.form.controls.metricas;
  }

  constructor() {
    effect(() => {
      const atual = this.projeto();

      this.metricas.clear();
      const linhas = atual?.metricas.length ? atual.metricas : [{ rotulo: '', valor: '' }];
      linhas.forEach((m) => this.metricas.push(this.novaMetrica(m.rotulo, m.valor)));

      this.form.patchValue({
        nome: atual?.nome ?? '',
        tipo: atual?.tipo ?? 'PROJETO',
        status: atual?.status ?? 'ATIVO',
        observacao: atual?.observacao ?? '',
      });
    });
  }

  readonly tentouSalvar = signal(false);

  private novaMetrica(rotulo = '', valor = '') {
    // Métrica é opcional: uma linha em branco não deve travar o formulário
    // inteiro (por isso sem Validators.required aqui) — ela só é
    // descartada do payload no submit, em vez de bloquear o "Salvar".
    return this.fb.nonNullable.group({
      rotulo: [rotulo],
      valor: [valor],
    });
  }

  adicionarMetrica(): void {
    this.metricas.push(this.novaMetrica());
  }

  removerMetrica(indice: number): void {
    this.metricas.removeAt(indice);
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
      tipo: valores.tipo,
      status: valores.status,
      observacao: valores.observacao || null,
      metricas: valores.metricas.filter((m) => m.rotulo.trim() || m.valor.trim()),
    });
  }
}
