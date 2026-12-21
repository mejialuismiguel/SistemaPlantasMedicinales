package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.cultivo.AvanceFicha;
import modelo.cultivo.EtapaOpcion;

/** Lee y actualiza avances y etapas de los lotes en SQLite. */
public class AvanceDAO extends BaseDAO {
    /** Usa la conexión compartida con la transacción del servicio. */
    public AvanceDAO(Connection connection) {
        super(connection);
    }

    /** Lista los avances de los lotes que pertenecen a un agricultor. */
    public List<AvanceFicha> listarPorAgricultor(int agricultorId)
            throws SQLException {
        // El filtro por propietario evita mezclar avances entre agricultores.
        String sql = "SELECT a.ID_AVANCE,l.NOMBRE AS NOMBRE_LOTE,"
            + "a.FECHA_OBSERVACION,a.ALTURA_PROMEDIO,"
            + "e.NOMBRE AS NOMBRE_ETAPA FROM AVANCE_CRECIMIENTO a "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=a.ID_LOTE "
            + "JOIN ETAPA_FENOLOGICA e ON e.ID_ETAPA=a.ID_ETAPA "
            + "WHERE l.ID_AGRICULTOR=? ORDER BY a.FECHA_OBSERVACION DESC";
        List<AvanceFicha> avances = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agricultorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    avances.add(new AvanceFicha(
                        result.getInt("ID_AVANCE"),
                        result.getString("NOMBRE_LOTE"),
                        result.getString("FECHA_OBSERVACION"),
                        result.getDouble("ALTURA_PROMEDIO"),
                        result.getString("NOMBRE_ETAPA")
                    ));
                }
            }
        }
        return avances;
    }

    /** Recupera las etapas que todavía pueden seleccionarse. */
    public List<EtapaOpcion> listarEtapasActivas() throws SQLException {
        String sql = "SELECT ID_ETAPA,NOMBRE,ORDEN FROM ETAPA_FENOLOGICA "
            + "WHERE ACTIVO=1 ORDER BY ORDEN";
        List<EtapaOpcion> etapas = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                etapas.add(new EtapaOpcion(
                    result.getInt("ID_ETAPA"), result.getString("NOMBRE"),
                    result.getInt("ORDEN")));
            }
        }
        return etapas;
    }

    /** Devuelve la fecha de siembra solo si el lote es del agricultor indicado. */
    public String fechaSiembra(int loteId, int agricultorId) throws SQLException {
        String sql = "SELECT FECHA_SIEMBRA FROM LOTE_SIEMBRA "
            + "WHERE ID_LOTE=? AND ID_AGRICULTOR=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loteId);
            statement.setInt(2, agricultorId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1) : null;
            }
        }
    }

    /** Confirma que la etapa elegida siga habilitada al guardar el avance. */
    public boolean etapaActiva(int etapaId) throws SQLException {
        String sql = "SELECT 1 FROM ETAPA_FENOLOGICA "
            + "WHERE ID_ETAPA=? AND ACTIVO=1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, etapaId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /** Guarda el avance y devuelve su identificador para registrar una foto. */
    public int insertar(int loteId, String fechaObservacion, double altura,
            int etapaId, String fechaRegistro) throws SQLException {
        ejecutar(
            "INSERT INTO AVANCE_CRECIMIENTO(ID_LOTE,FECHA_OBSERVACION,"
            + "ALTURA_PROMEDIO,ID_ETAPA,FECHA_REGISTRO) VALUES(?,?,?,?,?)",
            loteId, fechaObservacion, altura, etapaId, fechaRegistro);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT last_insert_rowid()");
             ResultSet result = statement.executeQuery()) {
            // SQLite conserva el ID generado por la última inserción de esta conexión.
            if (!result.next()) {
                throw new SQLException("No se pudo obtener el ID del avance");
            }
            return result.getInt(1);
        }
    }

    /** Busca la etapa del avance más reciente para actualizar el estado del lote. */
    public Integer etapaMasReciente(int loteId) throws SQLException {
        // Las fechas y el ID desempatan avances registrados en el mismo día.
        String sql = "SELECT ID_ETAPA FROM AVANCE_CRECIMIENTO "
            + "WHERE ID_LOTE=? ORDER BY FECHA_OBSERVACION DESC,"
            + "FECHA_REGISTRO DESC,ID_AVANCE DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loteId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : null;
            }
        }
    }

    /** Guarda en el lote la etapa que corresponde a su avance más reciente. */
    public void actualizarEtapaLote(int loteId, int etapaId) throws SQLException {
        ejecutar("UPDATE LOTE_SIEMBRA SET ID_ETAPA_ACTUAL=? WHERE ID_LOTE=?",
            etapaId, loteId);
    }
}
