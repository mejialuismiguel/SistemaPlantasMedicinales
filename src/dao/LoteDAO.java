package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.cultivo.LoteFicha;
import modelo.cultivo.LoteEstadoOpcion;
import modelo.catalogo.PlantaOpcion;

/** Consulta y registra lotes, aplicando filtros por el dueño agricultor. */
public class LoteDAO extends BaseDAO {
    /** Comparte la conexión activa con el servicio de cultivos. */
    public LoteDAO(Connection connection) {
        super(connection);
    }

    /** Lista los lotes de una cuenta sin exponer los de otros agricultores. */
    public List<LoteFicha> listarPorAgricultor(int agricultorId)
            throws SQLException {
        // El propietario forma parte del WHERE para no revelar lotes de otras cuentas.
        String sql = "SELECT l.ID_LOTE,l.CODIGO,l.NOMBRE,l.ID_PLANTA,"
            + "p.NOMBRE_COMUN,l.FECHA_SIEMBRA,l.ESTADO "
            + "FROM LOTE_SIEMBRA l JOIN PLANTA_MEDICINAL p "
            + "ON p.ID_PLANTA=l.ID_PLANTA WHERE l.ID_AGRICULTOR=? "
            + "ORDER BY l.ID_LOTE";
        List<LoteFicha> lotes = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agricultorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    lotes.add(new LoteFicha(
                        result.getInt("ID_LOTE"),
                        result.getString("CODIGO"),
                        result.getString("NOMBRE"),
                        result.getInt("ID_PLANTA"),
                        result.getString("NOMBRE_COMUN"),
                        result.getString("FECHA_SIEMBRA"),
                        result.getString("ESTADO")
                    ));
                }
            }
        }
        return lotes;
    }

    /** Devuelve plantas para vincularlas con un nuevo lote. */
    public List<PlantaOpcion> listarPlantas() throws SQLException {
        String sql = "SELECT ID_PLANTA,NOMBRE_COMUN FROM PLANTA_MEDICINAL "
            + "ORDER BY NOMBRE_COMUN,ID_PLANTA";
        List<PlantaOpcion> plantas = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                plantas.add(new PlantaOpcion(
                    result.getInt("ID_PLANTA"), result.getString("NOMBRE_COMUN")));
            }
        }
        return plantas;
    }

    /** Busca los lotes propios de una planta y agrega su etapa actual. */
    public List<LoteEstadoOpcion> listarPorPlantaYAgricultor(int plantaId,
            int agricultorId) throws SQLException {
        // LEFT JOIN conserva lotes que aún no tienen una etapa registrada.
        String sql = "SELECT l.ID_LOTE,l.NOMBRE,e.CODIGO FROM LOTE_SIEMBRA l "
            + "LEFT JOIN ETAPA_FENOLOGICA e ON e.ID_ETAPA=l.ID_ETAPA_ACTUAL "
            + "WHERE l.ID_PLANTA=? AND l.ID_AGRICULTOR=? ORDER BY l.ID_LOTE";
        List<LoteEstadoOpcion> lotes = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, plantaId);
            statement.setInt(2, agricultorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    lotes.add(new LoteEstadoOpcion(
                        result.getInt("ID_LOTE"), result.getString("NOMBRE"),
                        result.getString("CODIGO")));
                }
            }
        }
        return lotes;
    }

    /** Comprueba si el agricultor ya usa ese nombre para otro lote. */
    public boolean nombreOcupado(int agricultorId, String nombre)
            throws SQLException {
        String sql = "SELECT 1 FROM LOTE_SIEMBRA "
            + "WHERE ID_AGRICULTOR=? AND NOMBRE=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agricultorId);
            statement.setString(2, nombre);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /** Verifica tanto la existencia del lote como su propietario. */
    public boolean existeParaAgricultor(int loteId, int agricultorId)
            throws SQLException {
        // Validar ID y dueño en la misma consulta impide confiar solo en la vista.
        String sql = "SELECT 1 FROM LOTE_SIEMBRA "
            + "WHERE ID_LOTE=? AND ID_AGRICULTOR=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loteId);
            statement.setInt(2, agricultorId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /** Confirma que la planta seleccionada siga existiendo. */
    public boolean existePlanta(int plantaId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?")) {
            statement.setInt(1, plantaId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /** Calcula el siguiente código legible del lote. */
    public int siguienteCodigo() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) + 1 FROM LOTE_SIEMBRA");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    /** Inserta el lote con el agricultor autenticado como propietario. */
    public void insertar(LoteFicha lote, String codigo, int agricultorId)
            throws SQLException {
        ejecutar(
            "INSERT INTO LOTE_SIEMBRA(CODIGO,NOMBRE,ID_AGRICULTOR,ID_PLANTA,"
            + "FECHA_SIEMBRA) VALUES(?,?,?,?,?)",
            codigo, lote.nombre(), agricultorId, lote.plantaId(),
            lote.fechaSiembra());
    }
}
