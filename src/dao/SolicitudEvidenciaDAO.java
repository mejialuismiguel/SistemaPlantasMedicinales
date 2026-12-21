package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SolicitudEvidenciaDAO extends BaseDAO {
    public SolicitudEvidenciaDAO(Connection connection) {
        super(connection);
    }

    public boolean estaRespondida(int evidenciaId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM SOLICITUD_EVIDENCIA "
                + "WHERE ID_SOLICITUD_EVIDENCIA=? "
                + "AND FECHA_RESPUESTA IS NOT NULL")) {
            statement.setInt(1, evidenciaId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public void insertarSolicitud(int solicitudId, int agronomoId, String nota,
            String fechaSolicitud) throws SQLException {
        ejecutar(
            "INSERT INTO SOLICITUD_EVIDENCIA(ID_SOLICITUD,ID_AGRONOMO,NOTA,"
            + "FECHA_SOLICITUD) VALUES(?,?,?,?)",
            solicitudId, agronomoId, nota, fechaSolicitud);
    }

    public int registrarRespuesta(int evidenciaId, String fechaRespuesta,
            String comentario) throws SQLException {
        return ejecutar(
            "UPDATE SOLICITUD_EVIDENCIA SET FECHA_RESPUESTA=?,"
            + "COMENTARIO_RESPUESTA=? WHERE ID_SOLICITUD_EVIDENCIA=? "
            + "AND FECHA_RESPUESTA IS NULL",
            fechaRespuesta, comentario, evidenciaId);
    }
}
