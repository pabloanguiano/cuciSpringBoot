package security.jpa.ApiRest.ai.service;

import security.jpa.ApiRest.ai.dto.OllamaChatMessage;
import security.jpa.ApiRest.ai.dto.OllamaChatRequest;
import security.jpa.ApiRest.ai.dto.OllamaChatResponse;
import security.jpa.ApiRest.ai.dto.OllamaHeaderMapping;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Service;
import security.jpa.ApiRest.ai.client.OllamaClient;

import java.util.List;
import java.util.Map;

@Service
public class OllamaAiService {
    private final OllamaClient ollamaClient;
    private final JsonMapper jsonMapper;

    public OllamaAiService(OllamaClient ollamaClient, JsonMapper jsonMapper) {
        this.ollamaClient = ollamaClient;
        this.jsonMapper = jsonMapper;
    }

    public OllamaHeaderMapping interpretHeaders(List<String> headers) {

        if (headers == null || headers.isEmpty()) {
            throw new IllegalArgumentException("headers must not be empty");
        }

        String systemPrompt =  "Eres un asistente especializado en mapear encabezados de Excel.\n" +
        "Debes comparar el significado de cada encabezado con los campos esperados.\n" +
        "Si existe una correspondencia razonable, devuelve el encabezado original.\n" +
        "Si no existe, devuelve null.\n" +
        "No inventes campos ni valores.\n" +
        "Devuelve exclusivamente un objeto JSON válido.\n" +
        "Utiliza exactamente estas propiedades: fechaRecepcion, numeroSolicitud, tipoSolicitud, statusSolicitud, ures, proveedor, bolsa, fondo.\n" +
        "Los valores deben ser los encabezados originales de Excel o null.\n" +
        "No agregues propiedades adicionales ni explicaciones.";

        String userPrompt =
                "Encabezados Excel:\n"
                        + String.join("\n", headers)
                        + "\nCampos esperados: fechaRecepcion, numeroSolicitud, tipoSolicitud, statusSolicitud, ures, proveedor, bolsa, fondo";
// My json schema
            Map<String, Object> format = Map.of(
                    "type", "object",
                  "properties", Map.of(
                          "fechaRecepcion", Map.of("type", List.of("string", "null")),
                            "numeroSolicitud", Map.of("type", List.of("string", "null")),
                            "tipoSolicitud", Map.of("type", List.of("string", "null")),
                            "statusSolicitud", Map.of("type", List.of("string", "null")),
                            "ures", Map.of("type", List.of("string", "null")),
                            "proveedor", Map.of("type", List.of("string", "null")),
                            "bolsa", Map.of("type", List.of("string", "null")),
                            "fondo", Map.of("type", List.of("string", "null"))
                    ),
                    "required", List.of(
                            "fechaRecepcion",
                            "numeroSolicitud",
                        "tipoSolicitud",
                        "statusSolicitud",
                        "ures",
                        "proveedor",
                        "bolsa",
                        "fondo"
                ),
               "additionalProperties", false
        );

        List<OllamaChatMessage> messages = List.of(
                new OllamaChatMessage("system", systemPrompt),
                new OllamaChatMessage("user", userPrompt)
        );

        OllamaChatRequest request =
                new OllamaChatRequest("llama3.2:latest",
                        messages, false,format);

        OllamaChatResponse response = ollamaClient.chat(request);

        //System.out.println("RESPUESTA DE OLLAMA:");
        //System.out.println(response.message().content());

        OllamaHeaderMapping mapping = jsonMapper.readValue(
                response.message().content(),
                OllamaHeaderMapping.class
        );

        if (mapping == null) {
            throw new IllegalArgumentException(
                    "Ollama devolvió un mapeo vacío."
            );
        }

        if (!isValidMapping(mapping, headers) || !hasRequiredFields(mapping)) {
            throw new IllegalArgumentException("El mapeo contiene encabezados inválidos o faltan campos obligatorios.");
        }

        return mapping;
    }

    private boolean isValidHeader(String mappedHeader, List<String> headers) {

        return mappedHeader == null || headers.contains(mappedHeader);
    }

    private boolean isValidMapping(OllamaHeaderMapping mapping, List<String> headers) {
       return isValidHeader(mapping.fechaRecepcion(), headers)
               && isValidHeader(mapping.numeroSolicitud(), headers)
       &&  isValidHeader(mapping.tipoSolicitud(), headers)
               && isValidHeader(mapping.statusSolicitud(), headers)
               && isValidHeader(mapping.ures(),  headers)
               && isValidHeader(mapping.proveedor(),  headers)
               && isValidHeader(mapping.bolsa(),  headers)
               && isValidHeader(mapping.fondo(),  headers);



    }

    private boolean hasRequiredFields(OllamaHeaderMapping mapping) {
        return
               mapping.fechaRecepcion() != null && !mapping.fechaRecepcion().isBlank()
               && mapping.numeroSolicitud() != null && !mapping.numeroSolicitud().isBlank()
               && mapping.tipoSolicitud() != null && !mapping.tipoSolicitud().isBlank()
               && mapping.statusSolicitud() != null && !mapping.statusSolicitud().isBlank()
               && mapping.ures() != null && !mapping.ures().isBlank()
               && mapping.proveedor() != null && !mapping.proveedor().isBlank()
               && mapping.bolsa() != null && !mapping.bolsa().isBlank()
                && mapping.fondo() != null && !mapping.fondo().isBlank();

    }
}
