package com.financeiro.despesas.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cliente da API da Claude usado pelo módulo de assistente (chat).
 * A key só existe aqui no backend (variável de ambiente ANTHROPIC_API_KEY) -
 * nunca é exposta pro Angular.
 */
@Configuration
public class AnthropicConfig {

    @Bean
    public AnthropicClient anthropicClient(@Value("${anthropic.api-key:}") String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            // Sem key configurada: cria o client mesmo assim (lê de ANTHROPIC_API_KEY
            // do ambiente, se existir). As chamadas falham com erro claro se não houver key.
            return AnthropicOkHttpClient.fromEnv();
        }
        return AnthropicOkHttpClient.builder().apiKey(apiKey).build();
    }
}
