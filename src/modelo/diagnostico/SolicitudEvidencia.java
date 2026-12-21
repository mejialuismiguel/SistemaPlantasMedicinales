package modelo.diagnostico;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Solicitud de información adicional vinculada a un diagnóstico y agrónomo
 * mediante IDs; también guarda los datos de respuesta del agricultor.
 */
public class SolicitudEvidencia implements Validable {
    int idSolicitudEvidencia;
    int idSolicitud;
    int idAgronomo;
    String nota;
    String comentarioRespuesta;
    LocalDateTime fechaSolicitud;
    LocalDateTime fechaRespuesta;

    /** Requiere una nota con información suficiente para el agricultor. */
    @Override
    public List<String> validar() {
        return nota == null || nota.length() < 10
            ? List.of("Nota insuficiente") : List.of();
    }

    /** Distingue las peticiones que ya recibieron una respuesta. */
    boolean tieneRespuesta() {
        return fechaRespuesta != null;
    }
}
