package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SolicitudDiagnosticoDAO extends BaseDAO {
    public SolicitudDiagnosticoDAO(Connection connection) {
        super(connection);
    }

    public boolean existePendiente(int loteId) throws SQLException {
        String sql = "SELECT 1 FROM SOLICITUD_DIAGNOSTICO "
            + "WHERE ID_LOTE=? AND ESTADO='PENDIENTE'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loteId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public int siguienteCodigo() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) + 1 FROM SOLICITUD_DIAGNOSTICO");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public int insertar(String codigo, int loteId, String sintomas,
            String fechaSolicitud) throws SQLException {
        ejecutar(
            "INSERT INTO SOLICITUD_DIAGNOSTICO(CODIGO,ID_LOTE,"
            + "DESCRIPCION_SINTOMAS,FECHA_SOLICITUD,ESTADO) "
            + "VALUES(?,?,?,?, 'PENDIENTE')",
            codigo, loteId, sintomas, fechaSolicitud);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT last_insert_rowid()");
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("No se pudo obtener el ID de la solicitud");
            }
            return result.getInt(1);
        }
    }
}
