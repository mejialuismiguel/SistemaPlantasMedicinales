package controlador;

import java.sql.SQLException;
import java.util.Optional;
import java.util.OptionalInt;
import modelo.diagnostico.DetalleSolicitudDiagnostico;
import modelo.diagnostico.RegistroRespuestaEvidencia;
import servicios.ServicioDiagnosticos;
import vista.MisSolicitudesJFrame;

/** Coordina la consulta privada de solicitudes y la respuesta a evidencia. */
public class ControladorMisSolicitudes {
    private final MisSolicitudesJFrame vista;
    private final ServicioDiagnosticos servicio;
    private final int agricultorId;

    /** Conecta las acciones y carga solo las solicitudes del agricultor. */
    public ControladorMisSolicitudes(MisSolicitudesJFrame vista,
            ServicioDiagnosticos servicio, int agricultorId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agricultorId = agricultorId;
        // Ambas acciones usan el mismo ID autenticado para mantener el filtro de propiedad.
        vista.setAcciones(this::verEstado, this::responderEvidencia);
        actualizar();
    }

    /** Muestra el estado y resultado de la solicitud seleccionada. */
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

    /** Comprueba el estado antes de guardar el comentario y las fotografías. */
    private void responderEvidencia() {
        OptionalInt seleccion = vista.solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            DetalleSolicitudDiagnostico detalle =
                servicio.obtenerDetalleSolicitud(seleccion.getAsInt(), agricultorId);
            if (!"REQUIERE_INFORMACION".equals(detalle.estado())) {
                // Evita adjuntar respuestas a solicitudes que no pidieron evidencia.
                vista.mostrarError(
                    "La solicitud seleccionada no requiere evidencia adicional");
                return;
            }
            Optional<RegistroRespuestaEvidencia> respuesta =
                vista.solicitarRespuesta(detalle);
            if (respuesta.isEmpty()) {
                return;
            }
            // El servicio vuelve a comprobar dueño y estado antes de guardar.
            servicio.responderEvidencia(
                detalle.id(), respuesta.get(), agricultorId);
            actualizar();
            vista.mostrarMensaje("Evidencia enviada correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    /** Mantiene la tabla sincronizada con los datos del agricultor. */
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
