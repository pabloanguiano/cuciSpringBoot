package security.jpa.ApiRest.ai.dto;

import java.util.List;
import java.util.Map;

public record OllamaChatRequest(
        String model,
        List<OllamaChatMessage> messages,
        Boolean stream,
        Map<String,Object> format
) {
}
