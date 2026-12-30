package security.jpa.ApiRest.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public record OllamaChatResponse(
        String model,
        @JsonProperty("created_at")
        String createdAt,
        OllamaChatMessage message,
        Boolean done,
        @JsonProperty("done_reason")
        String doneReason) {
}
