package controlador;

import java.sql.SQLException;
import java.util.OptionalInt;
import modelo.comun.NotificacionFicha;
import servicios.ServicioNotificaciones;
import vista.NotificacionesJFrame;

/** Coordina la bandeja de notificaciones para la cuenta autenticada. */
public class ControladorNotificaciones {
    private final NotificacionesJFrame vista;
    private final ServicioNotificaciones servicio;
    private final int usuarioId;

    /** Configura la vista por rol, conecta el botón y carga sus avisos. */
    public ControladorNotificaciones(NotificacionesJFrame vista,
            ServicioNotificaciones servicio, int usuarioId, String rol) {
        this.vista = vista;
        this.servicio = servicio;
        this.usuarioId = usuarioId;
        vista.configurarRol(rol);
        // La acción y la consulta se limitan a la cuenta recibida al crear el controlador.
        vista.setAccionMarcarLeida(this::marcarLeida);
        actualizar();
    }

    /** Marca únicamente la notificación seleccionada del usuario actual. */
    private void marcarLeida() {
        OptionalInt seleccion = vista.notificacionSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            servicio.marcarLeida(seleccion.getAsInt(), usuarioId);
            actualizar();
            vista.mostrarMensaje("Notificación marcada como leída");
        } catch (Exception error) {
            // Recargar asegura que el estado visual coincida con lo que quedó en la base.
            actualizar();
            mostrarError(error);
        }
    }

    /** Obtiene del servicio las notificaciones destinadas a esta cuenta. */
    private void actualizar() {
        try {
            java.util.List<NotificacionFicha> notificaciones =
                servicio.listarParaUsuario(usuarioId);
            vista.mostrarNotificaciones(notificaciones);
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    private void mostrarError(Exception error) {
        vista.mostrarError(error.getMessage() == null
            ? "No se pudieron cargar las notificaciones"
            : error.getMessage());
    }
}
