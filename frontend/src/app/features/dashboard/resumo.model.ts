import { Despesa } from '../despesas/despesa.model';

export interface ResumoDespesas {
  mesReferencia: string;
  quantidadeItens: number;
  totalFixas: number;
  totalCartoes: number;
  totalGeral: number;
  totalPago: number;
  totalPendente: number;
  totalEmAtraso: number;
  pendencias: Despesa[];
  salarioClt: number;
  salarioPj: number;
  gastoClt: number;
  saldoClt: number;
}
