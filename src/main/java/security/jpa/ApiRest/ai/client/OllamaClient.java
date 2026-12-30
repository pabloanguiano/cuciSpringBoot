package security.jpa.ApiRest.ai.client;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import security.jpa.ApiRest.ai.dto.OllamaChatRequest;
import security.jpa.ApiRest.ai.dto.OllamaChatResponse;
import security.jpa.ApiRest.ai.dto.OllamaTagsResponse;

@Component
public class OllamaClient {

    private final RestClient restClient;

    public OllamaClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public OllamaTagsResponse getModels() {
        return restClient
                .get()
                .uri("/api/tags")
                .retrieve()
                .body(OllamaTagsResponse.class);
    }

    public OllamaChatResponse chat(OllamaChatRequest request) {
        return restClient
                .post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaChatResponse.class);
    }
}
