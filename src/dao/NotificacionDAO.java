package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.comun.NotificacionFicha;

/** Crea, consulta y actualiza avisos destinados a cuentas concretas. */
public class NotificacionDAO extends BaseDAO {
    /** Usa la conexión compartida por el servicio de notificaciones. */
    public NotificacionDAO(Connection connection) {
        super(connection);
    }

    /** Obtiene las cuentas que deben recibir avisos de un rol. */
    public List<Integer> usuariosPorRol(String rol) throws SQLException {
        List<Integer> usuarios = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ID_USUARIO FROM USUARIO WHERE ROL=?")) {
            statement.setString(1, rol);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    usuarios.add(result.getInt(1));
                }
            }
        }
        return usuarios;
    }

    /** Lista solo los avisos dirigidos al usuario solicitado. */
    public List<NotificacionFicha> listarParaUsuario(int usuarioId)
            throws SQLException {
        List<NotificacionFicha> notificaciones = new ArrayList<>();
        // El filtro se aplica en SQLite, antes de entregar resultados a la interfaz.
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ID_NOTIFICACION,TIPO,MENSAJE,FECHA_CREACION,LEIDA "
                + "FROM NOTIFICACION WHERE ID_USUARIO_DESTINO=? "
                + "ORDER BY FECHA_CREACION DESC,ID_NOTIFICACION DESC")) {
            statement.setInt(1, usuarioId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    notificaciones.add(new NotificacionFicha(
                        result.getInt("ID_NOTIFICACION"),
                        result.getString("TIPO"),
                        result.getString("MENSAJE"),
                        result.getString("FECHA_CREACION"),
                        result.getInt("LEIDA") != 0));
                }
            }
        }
        return notificaciones;
    }

    /** Marca como leída una notificación solo si pertenece a esa cuenta. */
    public int marcarLeida(int notificacionId, int usuarioId,
            String fechaLectura) throws SQLException {
        // La condición evita marcar avisos ajenos o cambiar uno ya leído.
        return ejecutar(
            "UPDATE NOTIFICACION SET LEIDA=1,FECHA_LECTURA=? "
            + "WHERE ID_NOTIFICACION=? AND ID_USUARIO_DESTINO=? AND LEIDA=0",
            fechaLectura, notificacionId, usuarioId);
    }

    /** Inserta un aviso asociado a la solicitud y a su destinatario. */
    public void insertar(int usuarioDestino, int solicitudId, String tipo,
            String mensaje, String fechaCreacion) throws SQLException {
        ejecutar(
            "INSERT INTO NOTIFICACION(ID_USUARIO_DESTINO,ID_SOLICITUD,TIPO,"
            + "MENSAJE,FECHA_CREACION) VALUES(?,?,?,?,?)",
            usuarioDestino, solicitudId, tipo, mensaje, fechaCreacion);
    }
}
