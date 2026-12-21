package modelo.cultivo;

import java.nio.file.Path;

/** Datos que el agricultor entrega para registrar un avance de su lote. */
public record RegistroAvance(
    int loteId,
    String fechaObservacion,
    String alturaPromedio,
    int etapaId,
    Path fotografia
) {
}
