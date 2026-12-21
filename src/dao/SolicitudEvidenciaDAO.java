package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Persiste las peticiones de información adicional y sus respuestas. */
public class SolicitudEvidenciaDAO extends BaseDAO {
    /** Reutiliza la conexión de la operación diagnóstica. */
    public SolicitudEvidenciaDAO(Connection connection) {
        super(connection);
    }

    /** Comprueba si ya se respondió una petición antes de aceptar otra respuesta. */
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

    /** Registra la petición de evidencia enviada por el agrónomo. */
    public void insertarSolicitud(int solicitudId, int agronomoId, String nota,
            String fechaSolicitud) throws SQLException {
        ejecutar(
            "INSERT INTO SOLICITUD_EVIDENCIA(ID_SOLICITUD,ID_AGRONOMO,NOTA,"
            + "FECHA_SOLICITUD) VALUES(?,?,?,?)",
            solicitudId, agronomoId, nota, fechaSolicitud);
    }

    /** Guarda la respuesta una sola vez y devuelve filas modificadas. */
    public int registrarRespuesta(int evidenciaId, String fechaRespuesta,
            String comentario) throws SQLException {
        // Solo una fila aún abierta puede cambiar; una segunda respuesta no sobrescribe la primera.
        return ejecutar(
            "UPDATE SOLICITUD_EVIDENCIA SET FECHA_RESPUESTA=?,"
            + "COMENTARIO_RESPUESTA=? WHERE ID_SOLICITUD_EVIDENCIA=? "
            + "AND FECHA_RESPUESTA IS NULL",
            fechaRespuesta, comentario, evidenciaId);
    }
}
