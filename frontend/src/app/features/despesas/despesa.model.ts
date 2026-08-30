export type StatusDespesa = 'PAGO' | 'PENDENTE' | 'EM_ATRASO';
export type CategoriaDespesa = 'FIXA' | 'CARTAO';
export type TipoDespesa = 'PESSOAL' | 'CASA' | 'ALEATORIO';

/** Alcance de uma edição numa despesa que faz parte de uma série (vínculo). */
export type EscopoEdicao = 'ESTE' | 'ESTE_E_FUTUROS' | 'TODOS';

export interface Despesa {
  id: number;
  descricao: string;
  observacao: string | null;
  fonte: string;
  parcelas: string;
  valor: number;
  status: StatusDespesa;
  categoria: CategoriaDespesa;
  tipo: TipoDespesa;
  mesReferencia: string;
  dataVencimento: string | null;
  /** Amarra as parcelas mensais da mesma recorrência. Null = despesa avulsa. */
  vinculoId: string | null;
  /** Se preenchido, esta despesa é um item dentro da fatura desse cartão. */
  cartaoPaiId: number | null;
  /** Só em cartões top-level: itens cadastrados dentro da fatura. */
  itens?: Despesa[] | null;
  /** Só em cartões: soma dos itens. */
  totalItens?: number | null;
  /** Só em cartões: valor da fatura − soma dos itens (pode ser negativo). */
  restante?: number | null;
  /** Só em cartões: frase pronta de reconciliação fatura × itens. */
  resumoCartao?: string | null;
  temNotaFiscal: boolean;
  notaFiscalNome: string | null;
}

export type DespesaPayload = Omit<
  Despesa,
  | 'id'
  | 'vinculoId'
  | 'itens'
  | 'totalItens'
  | 'restante'
  | 'resumoCartao'
  | 'temNotaFiscal'
  | 'notaFiscalNome'
>;

/** O que o formulário emite ao salvar. */
export interface DespesaSubmit {
  dados: DespesaPayload;
  /** Só usado na edição de uma despesa que faz parte de uma série. */
  escopo: EscopoEdicao;
  /** Só usado na criação: quantos meses consecutivos criar (inclui o próprio). */
  repetirMeses: number;
}

export const STATUS_LABEL: Record<string, string> = {
  PAGO: 'Pago',
  PENDENTE: 'Pendente',
  EM_ATRASO: 'Em atraso',
};

export const STATUS_OPCOES: StatusDespesa[] = ['PAGO', 'PENDENTE', 'EM_ATRASO'];

export const TIPO_LABEL: Record<string, string> = {
  CASA: 'Casa',
  PESSOAL: 'Pessoal',
  ALEATORIO: 'Aleatório',
};

/** Ordem em que os sub-grids de Fixas aparecem na tela. */
export const TIPO_OPCOES: TipoDespesa[] = ['CASA', 'PESSOAL', 'ALEATORIO'];

export const ESCOPO_LABEL: Record<EscopoEdicao, string> = {
  ESTE: 'Somente este mês',
  ESTE_E_FUTUROS: 'Este mês e os próximos',
  TODOS: 'Todos os meses',
};

export const ESCOPO_OPCOES: EscopoEdicao[] = ['ESTE', 'ESTE_E_FUTUROS', 'TODOS'];
