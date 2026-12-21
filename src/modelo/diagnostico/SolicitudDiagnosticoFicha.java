package modelo.diagnostico;

public record SolicitudDiagnosticoFicha(
    int id,
    String codigo,
    String nombreLote,
    String estado,
    String fechaSolicitud
) {
}
