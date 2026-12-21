package modelo.diagnostico;

/** Resumen de una solicitud para mostrarla en el listado del agricultor. */
public record SolicitudDiagnosticoFicha(
    int id,
    String codigo,
    String nombreLote,
    String estado,
    String fechaSolicitud
) {
}
