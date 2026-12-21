package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificacionDAO extends BaseDAO {
    public NotificacionDAO(Connection connection) {
        super(connection);
    }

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

    public void insertar(int usuarioDestino, int solicitudId, String tipo,
            String mensaje, String fechaCreacion) throws SQLException {
        ejecutar(
            "INSERT INTO NOTIFICACION(ID_USUARIO_DESTINO,ID_SOLICITUD,TIPO,"
            + "MENSAJE,FECHA_CREACION) VALUES(?,?,?,?,?)",
            usuarioDestino, solicitudId, tipo, mensaje, fechaCreacion);
    }
}
