package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.cultivo.AvanceFicha;
import modelo.cultivo.EtapaOpcion;

public class AvanceDAO extends BaseDAO {
    public AvanceDAO(Connection connection) {
        super(connection);
    }

    public List<AvanceFicha> listarPorAgricultor(int agricultorId)
            throws SQLException {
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

    public int insertar(int loteId, String fechaObservacion, double altura,
            int etapaId, String fechaRegistro) throws SQLException {
        ejecutar(
            "INSERT INTO AVANCE_CRECIMIENTO(ID_LOTE,FECHA_OBSERVACION,"
            + "ALTURA_PROMEDIO,ID_ETAPA,FECHA_REGISTRO) VALUES(?,?,?,?,?)",
            loteId, fechaObservacion, altura, etapaId, fechaRegistro);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT last_insert_rowid()");
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("No se pudo obtener el ID del avance");
            }
            return result.getInt(1);
        }
    }

    public Integer etapaMasReciente(int loteId) throws SQLException {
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

    public void actualizarEtapaLote(int loteId, int etapaId) throws SQLException {
        ejecutar("UPDATE LOTE_SIEMBRA SET ID_ETAPA_ACTUAL=? WHERE ID_LOTE=?",
            etapaId, loteId);
    }
}
