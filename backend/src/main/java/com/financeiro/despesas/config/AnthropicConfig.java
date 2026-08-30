package com.financeiro.despesas.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cliente da API da Claude usado pelo módulo de assistente (chat) e pelo
 * "melhorar texto". A key só existe aqui no backend (variável de ambiente
 * ANTHROPIC_API_KEY) - nunca é exposta pro Angular.
 */
@Configuration
public class AnthropicConfig {

    @Bean
    public AnthropicClient anthropicClient(
            @Value("${anthropic.api-key:}") String apiKey,
            @Value("${anthropic.workspace-id:}") String workspaceId) {

        AnthropicOkHttpClient.Builder builder = AnthropicOkHttpClient.builder();

        if (apiKey == null || apiKey.isBlank()) {
            // Sem key na config: lê de ANTHROPIC_API_KEY do ambiente, se existir.
            // As chamadas falham com erro claro se não houver key.
            builder.fromEnv();
        } else {
            builder.apiKey(apiKey);
        }

        // Keys "identity-linked" (que agem em várias workspaces) exigem o header
        // anthropic-workspace-id em cada request. Defina ANTHROPIC_WORKSPACE_ID
        // se a sua key for desse tipo (a API responde 400 explicando quando é).
        if (workspaceId != null && !workspaceId.isBlank()) {
            builder.putHeader("anthropic-workspace-id", workspaceId);
        }

        return builder.build();
    }
}
