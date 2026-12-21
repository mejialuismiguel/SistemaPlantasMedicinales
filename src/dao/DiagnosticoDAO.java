package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DiagnosticoDAO extends BaseDAO {
    public DiagnosticoDAO(Connection connection) {
        super(connection);
    }

    public boolean existeParaSolicitud(int solicitudId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM DIAGNOSTICO WHERE ID_SOLICITUD=?")) {
            statement.setInt(1, solicitudId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public void insertar(int solicitudId, int agronomoId, int afeccionId,
            String descripcion, String tratamiento, String fecha)
            throws SQLException {
        ejecutar(
            "INSERT INTO DIAGNOSTICO(ID_SOLICITUD,ID_AGRONOMO,ID_AFECCION,"
            + "DESCRIPCION_DIAGNOSTICO,TRATAMIENTO,FECHA_DIAGNOSTICO) "
            + "VALUES(?,?,?,?,?,?)",
            solicitudId, agronomoId, afeccionId, descripcion, tratamiento, fecha);
    }
}
