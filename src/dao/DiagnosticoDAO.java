package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Guarda diagnósticos y comprueba su relación con una solicitud. */
public class DiagnosticoDAO extends BaseDAO {
    /** Reutiliza la conexión de la transacción que gestiona el servicio. */
    public DiagnosticoDAO(Connection connection) {
        super(connection);
    }

    /** Comprueba que la solicitud no tenga ya un diagnóstico asociado. */
    public boolean existeParaSolicitud(int solicitudId) throws SQLException {
        // Esta consulta respalda la regla de un diagnóstico por solicitud.
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM DIAGNOSTICO WHERE ID_SOLICITUD=?")) {
            statement.setInt(1, solicitudId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /** Inserta el resultado emitido por el agrónomo. */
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
