package modelo.diagnostico;

import java.nio.file.Path;
import java.util.List;

/** Datos del lote, síntomas y fotografías para crear una solicitud diagnóstica. */
public record RegistroSolicitudDiagnostico(
    int loteId,
    String sintomas,
    List<Path> fotografias
) {
    /** Evita que la lista de fotos cambie después de construir el registro. */
    public RegistroSolicitudDiagnostico {
        fotografias = List.copyOf(fotografias);
    }
}
