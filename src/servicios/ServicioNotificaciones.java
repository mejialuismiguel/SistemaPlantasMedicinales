package servicios;

import dao.NotificacionDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import modelo.comun.NotificacionFicha;

public class ServicioNotificaciones {
    private final NotificacionDAO notificacionDAO;

    public ServicioNotificaciones(Connection connection) {
        this.notificacionDAO = new NotificacionDAO(connection);
    }

    public List<NotificacionFicha> listarParaUsuario(int usuarioId)
            throws SQLException {
        if (usuarioId <= 0) {
            throw new IllegalArgumentException("Usuario no válido");
        }
        return notificacionDAO.listarParaUsuario(usuarioId);
    }

    public void marcarLeida(int notificacionId, int usuarioId)
            throws SQLException {
        if (notificacionId <= 0 || usuarioId <= 0) {
            throw new IllegalArgumentException("Notificación o usuario no válido");
        }
        int actualizadas = notificacionDAO.marcarLeida(
            notificacionId, usuarioId, LocalDateTime.now().toString());
        if (actualizadas != 1) {
            throw new IllegalArgumentException(
                "La notificación ya fue leída o no pertenece a este usuario");
        }
    }
}
