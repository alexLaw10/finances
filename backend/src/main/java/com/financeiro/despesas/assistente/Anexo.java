package com.financeiro.despesas.assistente;

/** Um arquivo anexado a uma mensagem do chat (imagem, PDF ou texto). */
record Anexo(String nome, String contentType, byte[] conteudo) {
}
