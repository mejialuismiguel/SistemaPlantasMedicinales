package modelo.diagnostico;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Solicitud de diagnóstico asociada a un lote y con estados permitidos. */
public class SolicitudDiagnostico implements Validable {
    int idSolicitud;
    int idLote;
    String descripcionSintomas;
    EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    /** Rechaza solicitudes sin una descripción suficiente de los síntomas. */
    @Override
    public List<String> validar() {
        return descripcionSintomas == null || descripcionSintomas.length() < 10
            ? List.of("Síntomas insuficientes") : List.of();
    }

    /** Limita el flujo a los cambios permitidos entre estados de solicitud. */
    boolean puedeCambiarA(EstadoSolicitud nuevoEstado) {
        return estado == EstadoSolicitud.PENDIENTE
                && (nuevoEstado == EstadoSolicitud.REQUIERE_INFORMACION
                    || nuevoEstado == EstadoSolicitud.DIAGNOSTICADA)
            || estado == EstadoSolicitud.REQUIERE_INFORMACION
                && nuevoEstado == EstadoSolicitud.PENDIENTE;
    }
}
