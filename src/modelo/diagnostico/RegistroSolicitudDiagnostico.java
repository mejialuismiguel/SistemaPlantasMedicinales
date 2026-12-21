package modelo.diagnostico;

import java.nio.file.Path;
import java.util.List;

public record RegistroSolicitudDiagnostico(
    int loteId,
    String sintomas,
    List<Path> fotografias
) {
    public RegistroSolicitudDiagnostico {
        fotografias = List.copyOf(fotografias);
    }
}
