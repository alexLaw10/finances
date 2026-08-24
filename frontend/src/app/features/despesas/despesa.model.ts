export type StatusDespesa = 'PAGO' | 'PENDENTE' | 'EM_ATRASO';
export type CategoriaDespesa = 'FIXA' | 'CARTAO';

export interface Despesa {
  id: number;
  descricao: string;
  observacao: string | null;
  fonte: string;
  parcelas: string;
  valor: number;
  status: StatusDespesa;
  categoria: CategoriaDespesa;
  mesReferencia: string;
  dataVencimento: string | null;
  temNotaFiscal: boolean;
  notaFiscalNome: string | null;
}

export type DespesaPayload = Omit<Despesa, 'id' | 'temNotaFiscal' | 'notaFiscalNome'>;

export const STATUS_LABEL: Record<string, string> = {
  PAGO: 'Pago',
  PENDENTE: 'Pendente',
  EM_ATRASO: 'Em atraso',
};

export const STATUS_OPCOES: StatusDespesa[] = ['PAGO', 'PENDENTE', 'EM_ATRASO'];
