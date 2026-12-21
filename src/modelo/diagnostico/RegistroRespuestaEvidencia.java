package modelo.diagnostico;

import java.nio.file.Path;
import java.util.List;

/** Comentario y fotografías que el agricultor entrega como evidencia solicitada. */
public record RegistroRespuestaEvidencia(
    String comentario,
    List<Path> fotografias
) {
    /** Conserva una copia inmodificable de la lista recibida. */
    public RegistroRespuestaEvidencia {
        fotografias = List.copyOf(fotografias);
    }
}
