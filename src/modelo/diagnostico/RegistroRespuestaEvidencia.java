package modelo.diagnostico;

import java.nio.file.Path;
import java.util.List;

public record RegistroRespuestaEvidencia(
    String comentario,
    List<Path> fotografias
) {
    public RegistroRespuestaEvidencia {
        fotografias = List.copyOf(fotografias);
    }
}
