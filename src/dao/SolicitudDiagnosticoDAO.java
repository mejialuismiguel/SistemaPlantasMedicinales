package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import modelo.diagnostico.DetalleSolicitudDiagnostico;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;
import modelo.diagnostico.SolicitudDiagnosticoFicha;

/** Persiste solicitudes de diagnóstico y controla sus estados y propietarios. */
public class SolicitudDiagnosticoDAO extends BaseDAO {
    /** Comparte la conexión para que cambios relacionados usen una transacción. */
    public SolicitudDiagnosticoDAO(Connection connection) {
        super(connection);
    }

    /** Evita crear una segunda solicitud pendiente para el mismo lote. */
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

    /** Calcula el siguiente código visible para una solicitud. */
    public int siguienteCodigo() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) + 1 FROM SOLICITUD_DIAGNOSTICO");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    /** Crea la solicitud en estado pendiente y devuelve su identificador. */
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

    /** Lista las solicitudes asociadas a lotes de un agricultor. */
    public List<SolicitudDiagnosticoFicha> listarParaAgricultor(
            int agricultorId) throws SQLException {
        String sql = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.ESTADO,"
            + "s.FECHA_SOLICITUD FROM SOLICITUD_DIAGNOSTICO s "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
            + "WHERE l.ID_AGRICULTOR=? ORDER BY s.FECHA_SOLICITUD DESC";
        List<SolicitudDiagnosticoFicha> solicitudes = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agricultorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    solicitudes.add(new SolicitudDiagnosticoFicha(
                        result.getInt("ID_SOLICITUD"),
                        result.getString("CODIGO"),
                        result.getString("NOMBRE"),
                        result.getString("ESTADO"),
                        result.getString("FECHA_SOLICITUD")));
                }
            }
        }
        return solicitudes;
    }

    /** Devuelve el detalle solo si la solicitud pertenece al agricultor. */
    public Optional<DetalleSolicitudDiagnostico> detalleParaAgricultor(
            int solicitudId, int agricultorId) throws SQLException {
        // Los LEFT JOIN mantienen disponible el detalle aunque no haya diagnóstico
        // o petición de evidencia; la subconsulta elige la petición aún sin responder.
        String sql = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.ESTADO,"
            + "s.DESCRIPCION_SINTOMAS,s.FECHA_SOLICITUD,a.NOMBRE AS AFECCION,"
            + "d.DESCRIPCION_DIAGNOSTICO,d.TRATAMIENTO,d.FECHA_DIAGNOSTICO,"
            + "e.ID_SOLICITUD_EVIDENCIA,e.NOTA "
            + "FROM SOLICITUD_DIAGNOSTICO s "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
            + "LEFT JOIN DIAGNOSTICO d ON d.ID_SOLICITUD=s.ID_SOLICITUD "
            + "LEFT JOIN PLAGA_ENFERMEDAD a ON a.ID_AFECCION=d.ID_AFECCION "
            + "LEFT JOIN SOLICITUD_EVIDENCIA e ON "
            + "e.ID_SOLICITUD_EVIDENCIA=(SELECT se.ID_SOLICITUD_EVIDENCIA "
            + "FROM SOLICITUD_EVIDENCIA se WHERE se.ID_SOLICITUD=s.ID_SOLICITUD "
            + "AND se.FECHA_RESPUESTA IS NULL "
            + "ORDER BY se.ID_SOLICITUD_EVIDENCIA DESC LIMIT 1) "
            + "WHERE s.ID_SOLICITUD=? AND l.ID_AGRICULTOR=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, solicitudId);
            statement.setInt(2, agricultorId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                int evidenciaId = result.getInt("ID_SOLICITUD_EVIDENCIA");
                // JDBC entrega 0 para un entero SQL NULL; wasNull distingue ese caso.
                Integer evidenciaPendienteId = result.wasNull()
                    ? null : evidenciaId;
                return Optional.of(new DetalleSolicitudDiagnostico(
                    result.getInt("ID_SOLICITUD"),
                    result.getString("CODIGO"),
                    result.getString("NOMBRE"),
                    result.getString("ESTADO"),
                    result.getString("DESCRIPCION_SINTOMAS"),
                    result.getString("FECHA_SOLICITUD"),
                    result.getString("AFECCION"),
                    result.getString("DESCRIPCION_DIAGNOSTICO"),
                    result.getString("TRATAMIENTO"),
                    result.getString("FECHA_DIAGNOSTICO"),
                    evidenciaPendienteId,
                    result.getString("NOTA")));
            }
        }
    }

    /** Devuelve a pendiente la solicitud propia que esperaba evidencia. */
    public int actualizarAPendiente(int solicitudId, int agricultorId)
            throws SQLException {
        // Estado y propietario se comprueban en el UPDATE para evitar cambios ajenos.
        return ejecutar(
            "UPDATE SOLICITUD_DIAGNOSTICO SET ESTADO='PENDIENTE' "
            + "WHERE ID_SOLICITUD=? AND ESTADO='REQUIERE_INFORMACION' "
            + "AND EXISTS (SELECT 1 FROM LOTE_SIEMBRA l "
            + "WHERE l.ID_LOTE=SOLICITUD_DIAGNOSTICO.ID_LOTE "
            + "AND l.ID_AGRICULTOR=?)",
            solicitudId, agricultorId);
    }

    /** Lista las solicitudes que un agrónomo puede atender. */
    public List<SolicitudDiagnosticoFicha> listarPendientes()
            throws SQLException {
        String sql = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.ESTADO,"
            + "s.FECHA_SOLICITUD FROM SOLICITUD_DIAGNOSTICO s "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
            + "WHERE s.ESTADO='PENDIENTE' ORDER BY s.FECHA_SOLICITUD";
        List<SolicitudDiagnosticoFicha> solicitudes = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                solicitudes.add(new SolicitudDiagnosticoFicha(
                    result.getInt("ID_SOLICITUD"),
                    result.getString("CODIGO"),
                    result.getString("NOMBRE"),
                    result.getString("ESTADO"),
                    result.getString("FECHA_SOLICITUD")));
            }
        }
        return solicitudes;
    }

    /** Recupera la información necesaria para diagnosticar una solicitud pendiente. */
    public Optional<SolicitudDiagnosticoPendiente> obtenerPendiente(
            int solicitudId) throws SQLException {
        // El filtro de estado impide abrir como pendiente una solicitud ya atendida.
        String sql = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,l.ID_PLANTA,"
            + "s.DESCRIPCION_SINTOMAS,s.FECHA_SOLICITUD,"
            + "(SELECT COUNT(*) FROM FOTOGRAFIA f "
            + "WHERE f.ID_SOLICITUD=s.ID_SOLICITUD) AS CANTIDAD_FOTOGRAFIAS "
            + "FROM SOLICITUD_DIAGNOSTICO s "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
            + "WHERE s.ID_SOLICITUD=? AND s.ESTADO='PENDIENTE'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, solicitudId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(new SolicitudDiagnosticoPendiente(
                    result.getInt("ID_SOLICITUD"),
                    result.getString("CODIGO"),
                    result.getString("NOMBRE"),
                    result.getInt("ID_PLANTA"),
                    result.getString("DESCRIPCION_SINTOMAS"),
                    result.getString("FECHA_SOLICITUD"),
                    result.getInt("CANTIDAD_FOTOGRAFIAS")));
            }
        }
    }

    /** Encuentra al agricultor propietario para enviarle una notificación. */
    public OptionalInt agricultorDeSolicitud(int solicitudId)
            throws SQLException {
        // OptionalInt representa explícitamente que la solicitud podría no existir.
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT l.ID_AGRICULTOR FROM SOLICITUD_DIAGNOSTICO s "
                + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
                + "WHERE s.ID_SOLICITUD=?")) {
            statement.setInt(1, solicitudId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                    ? OptionalInt.of(result.getInt(1)) : OptionalInt.empty();
            }
        }
    }

    /** Cambia una solicitud pendiente al estado de diagnóstico terminado. */
    public int marcarDiagnosticada(int solicitudId) throws SQLException {
        return cambiarEstadoPendiente(solicitudId, "DIAGNOSTICADA");
    }

    /** Cambia una solicitud pendiente al estado de información requerida. */
    public int marcarRequiereInformacion(int solicitudId) throws SQLException {
        return cambiarEstadoPendiente(solicitudId, "REQUIERE_INFORMACION");
    }

    /** Evita sobrescribir solicitudes que ya dejaron de estar pendientes. */
    private int cambiarEstadoPendiente(int solicitudId, String estado)
            throws SQLException {
        // La condición protege contra dos acciones concurrentes sobre la misma solicitud.
        return ejecutar(
            "UPDATE SOLICITUD_DIAGNOSTICO SET ESTADO=? "
            + "WHERE ID_SOLICITUD=? AND ESTADO='PENDIENTE'",
            estado, solicitudId);
    }
}
