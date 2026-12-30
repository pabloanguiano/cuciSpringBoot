package security.jpa.ApiRest.ai.dto;

public record OllamaHeaderMapping(
        String fechaRecepcion,
        String numeroSolicitud,
        String tipoSolicitud,
        String statusSolicitud,
        String ures,
        String proveedor,
        String bolsa,
        String fondo
) {
}
