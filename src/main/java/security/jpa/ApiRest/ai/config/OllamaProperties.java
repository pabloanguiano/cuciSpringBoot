package security.jpa.ApiRest.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ollama.api")
public record OllamaProperties(String baseUrl) {
}
