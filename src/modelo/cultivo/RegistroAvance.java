package modelo.cultivo;

import java.nio.file.Path;

public record RegistroAvance(
    int loteId,
    String fechaObservacion,
    String alturaPromedio,
    int etapaId,
    Path fotografia
) {
}
