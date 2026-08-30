import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MascaraMoedaDirective } from '../../shared/mascara-moeda.directive';
import { RevisarTextoBotao } from '../../shared/revisar-texto-botao';
import {
  CategoriaDespesa,
  Despesa,
  DespesaSubmit,
  ESCOPO_LABEL,
  ESCOPO_OPCOES,
  EscopoEdicao,
  StatusDespesa,
  TipoDespesa,
} from './despesa.model';

/** Cartão-fatura ao qual um novo item vai ser vinculado. */
export interface CartaoPaiRef {
  id: number;
  nome: string;
  mes: string;
}

@Component({
  selector: 'app-despesa-form',
  imports: [ReactiveFormsModule, MascaraMoedaDirective, RevisarTextoBotao],
  templateUrl: './despesa-form.html',
  styleUrl: './despesa-form.scss',
})
export class DespesaForm {
  private readonly fb = inject(FormBuilder);

  readonly despesa = input<Despesa | null>(null);
  readonly mesPadrao = input<string>('');
  /** Preenchido quando o form abre pra criar um item dentro de uma fatura de cartão. */
  readonly cartaoPai = input<CartaoPaiRef | null>(null);

  readonly salvar = output<DespesaSubmit>();
  readonly cancelar = output<void>();

  readonly escopoLabel = ESCOPO_LABEL;
  readonly escopoOpcoes = ESCOPO_OPCOES;

  /** Item de cartão: criando um novo (cartaoPai) ou editando um existente. */
  readonly ehItemCartao = computed(() => !!this.cartaoPai() || !!this.despesa()?.cartaoPaiId);

  readonly titulo = computed(() => {
    const card = this.cartaoPai();
    if (card) return `Novo item — ${card.nome}`;
    if (this.despesa()?.cartaoPaiId) return 'Editar item da fatura';
    return this.despesa() ? 'Editar despesa' : 'Nova despesa';
  });

  readonly ehCriacao = computed(() => !this.despesa());

  /** Escolher alcance faz sentido ao editar qualquer despesa que faz parte de
   * uma série (fixa recorrente OU item de cartão replicado por vários meses). */
  readonly ehSerie = computed(() => !!this.despesa()?.vinculoId);

  readonly form = this.fb.nonNullable.group({
    descricao: ['', Validators.required],
    observacao: [''],
    fonte: ['CLT', Validators.required],
    parcelas: ['À vista', Validators.required],
    valor: [0, [Validators.required, Validators.min(0)]],
    status: ['PENDENTE' as StatusDespesa, Validators.required],
    categoria: ['FIXA' as CategoriaDespesa, Validators.required],
    tipo: ['ALEATORIO' as TipoDespesa, Validators.required],
    mesReferencia: ['', [Validators.required, Validators.pattern(/^\d{4}-(0[1-9]|1[0-2])$/)]],
    dataVencimento: [''],
    escopo: ['TODOS' as EscopoEdicao, Validators.required],
    repetirMeses: [1, [Validators.required, Validators.min(1), Validators.max(120)]],
  });

  constructor() {
    effect(() => {
      const atual = this.despesa();
      const card = this.cartaoPai();
      this.form.reset({
        descricao: atual?.descricao ?? '',
        observacao: atual?.observacao ?? '',
        fonte: atual?.fonte ?? 'CLT',
        parcelas: atual?.parcelas ?? 'À vista',
        valor: atual?.valor ?? 0,
        status: atual?.status ?? 'PENDENTE',
        categoria: card || atual?.cartaoPaiId ? 'CARTAO' : (atual?.categoria ?? 'FIXA'),
        tipo: atual?.tipo ?? 'ALEATORIO',
        mesReferencia: atual?.mesReferencia ?? card?.mes ?? this.mesPadrao(),
        dataVencimento: atual?.dataVencimento ?? '',
        escopo: 'TODOS',
        repetirMeses: 1,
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
      dados: {
        descricao: valores.descricao,
        observacao: valores.observacao || null,
        fonte: valores.fonte,
        parcelas: valores.parcelas,
        valor: Number(valores.valor),
        status: valores.status,
        categoria: this.ehItemCartao() ? 'CARTAO' : valores.categoria,
        tipo: valores.tipo,
        mesReferencia: valores.mesReferencia,
        dataVencimento: valores.dataVencimento || null,
        cartaoPaiId: this.cartaoPai()?.id ?? this.despesa()?.cartaoPaiId ?? null,
      },
      escopo: this.ehSerie() ? valores.escopo : 'ESTE',
      repetirMeses: this.ehCriacao() && !this.ehItemCartao() ? Number(valores.repetirMeses) : 1,
    });
  }
}
