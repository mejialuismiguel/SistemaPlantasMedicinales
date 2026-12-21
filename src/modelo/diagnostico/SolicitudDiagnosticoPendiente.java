package modelo.diagnostico;

/** Datos de una solicitud pendiente que el agrónomo necesita para atenderla. */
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
