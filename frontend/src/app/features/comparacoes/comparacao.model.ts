export interface ItemComparacao {
  nome: string;
  valor: number;
  link: string | null;
  comprado: boolean;
}

export interface Comparacao {
  id: number;
  titulo: string;
  observacao: string | null;
  itens: ItemComparacao[];
  quantidadeItens: number;
  quantidadeComprados: number;
  totalGeral: number;
  totalComprado: number;
  totalPendente: number;
}

export type ComparacaoPayload = Pick<Comparacao, 'titulo' | 'observacao' | 'itens'>;
