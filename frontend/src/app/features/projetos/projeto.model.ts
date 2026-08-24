export type TipoProjeto = 'RENDA_EXTRA' | 'PROJETO' | 'META_COMPRA';
export type StatusProjeto = 'ATIVO' | 'PLANEJANDO' | 'PAUSADO' | 'CONCLUIDO';

export interface ProjetoMetrica {
  rotulo: string;
  valor: string;
}

export interface Projeto {
  id: number;
  nome: string;
  tipo: TipoProjeto;
  status: StatusProjeto;
  observacao: string | null;
  metricas: ProjetoMetrica[];
}

export type ProjetoPayload = Omit<Projeto, 'id'>;

export const TIPO_LABEL: Record<string, string> = {
  RENDA_EXTRA: 'Renda extra',
  PROJETO: 'Projeto',
  META_COMPRA: 'Meta de compra',
};

export const STATUS_PROJETO_LABEL: Record<string, string> = {
  ATIVO: 'Ativo',
  PLANEJANDO: 'Planejando',
  PAUSADO: 'Pausado',
  CONCLUIDO: 'Concluído',
};
