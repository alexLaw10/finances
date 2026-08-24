export interface PatrimonioItem {
  id: number;
  nome: string;
  valorAtual: number;
  metaMensal: number;
  percentualDoSalarioClt: number;
  metaTotal: number | null;
  percentualMetaTotalAtingido: number | null;
}

export type PatrimonioItemPayload = Pick<PatrimonioItem, 'nome' | 'valorAtual' | 'metaMensal' | 'metaTotal'>;
