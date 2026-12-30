package security.jpa.ApiRest.controller;


import org.springframework.web.bind.annotation.*;
import security.jpa.ApiRest.ai.client.OllamaClient;
import security.jpa.ApiRest.ai.dto.OllamaChatRequest;
import security.jpa.ApiRest.ai.dto.OllamaChatResponse;
import security.jpa.ApiRest.ai.dto.OllamaHeaderMapping;
import security.jpa.ApiRest.ai.dto.OllamaTagsResponse;
import security.jpa.ApiRest.ai.service.OllamaAiService;

import java.util.List;

@RestController
@RequestMapping("/api/ollama")
public class OllamaController {

   private final OllamaClient ollamaClient;

   private final OllamaAiService ollamaAiService;

    public OllamaController(OllamaClient ollamaClient, OllamaAiService ollamaAiService) {
        this.ollamaClient = ollamaClient;
        this.ollamaAiService = ollamaAiService;
    }

    @GetMapping("/models")
    public OllamaTagsResponse getModelsOllama() {
        return ollamaClient.getModels();
    }

    @PostMapping("/chat")
    public OllamaChatResponse chat(@RequestBody OllamaChatRequest request){
        return ollamaClient.chat(request);
    }

    @PostMapping("/mappingHeaders")
    public OllamaHeaderMapping mappingHeaders(@RequestBody List<String> headers){
        return ollamaAiService.interpretHeaders(headers);
    }
}
