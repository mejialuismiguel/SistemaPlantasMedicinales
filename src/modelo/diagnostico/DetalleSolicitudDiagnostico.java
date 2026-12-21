package modelo.diagnostico;

public record DetalleSolicitudDiagnostico(
    int id,
    String codigo,
    String nombreLote,
    String estado,
    String sintomas,
    String fechaSolicitud,
    String afeccion,
    String descripcionDiagnostico,
    String tratamiento,
    String fechaDiagnostico,
    Integer evidenciaPendienteId,
    String notaEvidencia
) {
}
