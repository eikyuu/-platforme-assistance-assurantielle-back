package dev.vincentduget.platformeassistanceassurantielleback.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configure le ChatClient Spring AI utilisé par le pipeline RAG.
 * Le bean est construit depuis le Builder auto-configuré par Spring AI
 * (qui pointe sur Ollama via application.properties).
 * Exposé en tant que bean pour faciliter le mock dans les tests unitaires.
 */
@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
