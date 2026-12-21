package controlador;

import java.sql.SQLException;
import java.util.Optional;
import java.util.OptionalInt;
import modelo.diagnostico.DetalleSolicitudDiagnostico;
import modelo.diagnostico.RegistroRespuestaEvidencia;
import servicios.ServicioDiagnosticos;
import vista.MisSolicitudesJFrame;

public class ControladorMisSolicitudes {
    private final MisSolicitudesJFrame vista;
    private final ServicioDiagnosticos servicio;
    private final int agricultorId;

    public ControladorMisSolicitudes(MisSolicitudesJFrame vista,
            ServicioDiagnosticos servicio, int agricultorId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agricultorId = agricultorId;
        vista.setAcciones(this::verEstado, this::responderEvidencia);
        actualizar();
    }

    private void verEstado() {
        OptionalInt seleccion = vista.solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            DetalleSolicitudDiagnostico detalle =
                servicio.obtenerDetalleSolicitud(seleccion.getAsInt(), agricultorId);
            vista.mostrarDetalle(detalle);
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void responderEvidencia() {
        OptionalInt seleccion = vista.solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            DetalleSolicitudDiagnostico detalle =
                servicio.obtenerDetalleSolicitud(seleccion.getAsInt(), agricultorId);
            if (!"REQUIERE_INFORMACION".equals(detalle.estado())) {
                vista.mostrarError(
                    "La solicitud seleccionada no requiere evidencia adicional");
                return;
            }
            Optional<RegistroRespuestaEvidencia> respuesta =
                vista.solicitarRespuesta(detalle);
            if (respuesta.isEmpty()) {
                return;
            }
            servicio.responderEvidencia(
                detalle.id(), respuesta.get(), agricultorId);
            actualizar();
            vista.mostrarMensaje("Evidencia enviada correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void actualizar() {
        try {
            vista.mostrarSolicitudes(servicio.listarSolicitudes(agricultorId));
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    private void mostrarError(Exception error) {
        vista.mostrarError(error.getMessage() == null
            ? "No se pudo completar la operación"
            : error.getMessage());
    }
}
