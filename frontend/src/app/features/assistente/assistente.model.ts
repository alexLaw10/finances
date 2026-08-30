export type PapelMensagem = 'usuario' | 'assistente';

/** Referência leve a um arquivo anexado, só pra exibir o chip na mensagem. */
export interface AnexoRef {
  nome: string;
  tipo: string;
}

export interface MensagemChat {
  papel: PapelMensagem;
  texto: string;
  anexos?: AnexoRef[];
  pendente?: boolean;
  erro?: boolean;
}
