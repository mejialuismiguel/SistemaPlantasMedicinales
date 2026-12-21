package controlador;

import java.sql.SQLException;
import java.util.OptionalInt;
import modelo.comun.NotificacionFicha;
import servicios.ServicioNotificaciones;
import vista.NotificacionesJFrame;

public class ControladorNotificaciones {
    private final NotificacionesJFrame vista;
    private final ServicioNotificaciones servicio;
    private final int usuarioId;

    public ControladorNotificaciones(NotificacionesJFrame vista,
            ServicioNotificaciones servicio, int usuarioId, String rol) {
        this.vista = vista;
        this.servicio = servicio;
        this.usuarioId = usuarioId;
        vista.configurarRol(rol);
        vista.setAccionMarcarLeida(this::marcarLeida);
        actualizar();
    }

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
            actualizar();
            mostrarError(error);
        }
    }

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
