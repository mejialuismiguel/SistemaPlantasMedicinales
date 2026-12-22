package modelo.diagnostico;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Solicitud de información adicional vinculada a una solicitud de diagnóstico
 * y a un agrónomo mediante IDs; también guarda la respuesta del agricultor.
 */
public class SolicitudEvidencia {
    int idSolicitudEvidencia;
    int idSolicitud;
    int idAgronomo;
    String nota;
    String comentarioRespuesta;
    LocalDateTime fechaSolicitud;
    LocalDateTime fechaRespuesta;
    /** Distingue las peticiones que ya recibieron una respuesta. */
    boolean tieneRespuesta() {
        return fechaRespuesta != null;
    }
}
