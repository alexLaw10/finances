export interface DividaParcela {
  vencimento: string;
  valor: number;
  fonte: string;
  paga: boolean;
}

export interface Divida {
  id: number;
  nome: string;
  comJuros: boolean;
  valorTotal: number;
  fonte: string;
  parcelas: DividaParcela[];
  parcelasPagas: number;
  totalParcelas: number;
  proximoVencimento: string | null;
}

export type DividaPayload = Omit<Divida, 'id' | 'parcelasPagas' | 'totalParcelas' | 'proximoVencimento'>;
