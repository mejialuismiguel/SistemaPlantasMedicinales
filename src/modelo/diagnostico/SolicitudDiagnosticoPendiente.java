package modelo.diagnostico;

public record SolicitudDiagnosticoPendiente(
    int id,
    String codigo,
    String nombreLote,
    int plantaId,
    String sintomas,
    String fechaSolicitud,
    int cantidadFotografias
) {
}
