export type PapelMensagem = 'usuario' | 'assistente';

export interface MensagemChat {
  papel: PapelMensagem;
  texto: string;
  pendente?: boolean;
  erro?: boolean;
}
