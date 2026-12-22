package modelo.diagnostico;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Solicitud asociada a un lote mediante {@code idLote}.
 * El lote se representa aquí por su ID; la clave foránea correspondiente está
 * definida en SQLite y el estado controla qué cambios son válidos.
 */
public class SolicitudDiagnostico {
    int idSolicitud;
    int idLote;
    String descripcionSintomas;
    EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    /** Limita el flujo a los cambios permitidos entre estados de solicitud. */
    boolean puedeCambiarA(EstadoSolicitud nuevoEstado) {
        return estado == EstadoSolicitud.PENDIENTE
                && (nuevoEstado == EstadoSolicitud.REQUIERE_INFORMACION
                    || nuevoEstado == EstadoSolicitud.DIAGNOSTICADA)
            || estado == EstadoSolicitud.REQUIERE_INFORMACION
                && nuevoEstado == EstadoSolicitud.PENDIENTE;
    }
}
