package modelo.diagnostico;

/** Datos que el agrónomo proporciona para resolver una solicitud. */
public record RegistroDiagnostico(
    int afeccionId,
    String descripcion,
    String tratamiento
) {
}
