package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Comparte operaciones SQL parametrizadas para evitar repetir JDBC en cada DAO. */
public class BaseDAO {
    protected final Connection connection;

    /** Conserva la conexión que los DAO específicos utilizarán. */
    public BaseDAO(Connection connection) {
        this.connection = connection;
    }

    /** Ejecuta una escritura y devuelve la cantidad de filas afectadas. */
    public int ejecutar(String sql, Object... args) throws SQLException {
        try (PreparedStatement sentencia = connection.prepareStatement(sql)) {
            // Cada argumento ocupa el siguiente marcador ? del SQL.
            for (int i = 0; i < args.length; i++) {
                sentencia.setObject(i + 1, args[i]);
            }
            return sentencia.executeUpdate();
        }
    }

    /** Ejecuta una consulta y transforma cada fila en un mapa por nombre de columna. */
    public List<Map<String, Object>> consultar(String sql, Object... args)
            throws SQLException {
        List<Map<String, Object>> filas = new ArrayList<>();
        try (PreparedStatement sentencia = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                sentencia.setObject(i + 1, args[i]);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                ResultSetMetaData columnas = resultado.getMetaData();
                while (resultado.next()) {
                    Map<String, Object> fila = new LinkedHashMap<>();
                    for (int i = 1; i <= columnas.getColumnCount(); i++) {
                        // El nombre de columna permite leer resultados sin depender del orden.
                        fila.put(
                            columnas.getColumnLabel(i), resultado.getObject(i));
                    }
                    filas.add(fila);
                }
            }
        }
        return filas;
    }
}
