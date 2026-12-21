package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.catalogo.AfeccionOpcion;
import modelo.catalogo.AfeccionFicha;
import modelo.catalogo.PlantaOpcion;

public class AfeccionDAO extends BaseDAO {
    public AfeccionDAO(Connection connection) {
        super(connection);
    }

    public List<AfeccionFicha> listar() throws SQLException {
        String sql = "SELECT ID_AFECCION,CODIGO,NOMBRE,TIPO,SINTOMAS,"
            + "TRATAMIENTO_SUGERIDO FROM PLAGA_ENFERMEDAD ORDER BY ID_AFECCION";
        List<AfeccionFicha> afecciones = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                afecciones.add(mapear(result));
            }
        }
        return afecciones;
    }

    public List<AfeccionOpcion> listarPorPlanta(int plantaId)
            throws SQLException {
        String sql = "SELECT a.ID_AFECCION,a.NOMBRE,a.TIPO "
            + "FROM PLAGA_ENFERMEDAD a JOIN PLANTA_AFECCION pa "
            + "ON pa.ID_AFECCION=a.ID_AFECCION WHERE pa.ID_PLANTA=? "
            + "ORDER BY a.NOMBRE,a.ID_AFECCION";
        List<AfeccionOpcion> opciones = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, plantaId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    opciones.add(new AfeccionOpcion(
                        result.getInt("ID_AFECCION"),
                        result.getString("NOMBRE"),
                        result.getString("TIPO")));
                }
            }
        }
        return opciones;
    }

    public boolean estaAsociada(int plantaId, int afeccionId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM PLANTA_AFECCION "
                + "WHERE ID_PLANTA=? AND ID_AFECCION=?")) {
            statement.setInt(1, plantaId);
            statement.setInt(2, afeccionId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public List<AfeccionFicha> buscarPorNombre(String filtro) throws SQLException {
        String sql = "SELECT ID_AFECCION,CODIGO,NOMBRE,TIPO,SINTOMAS,"
            + "TRATAMIENTO_SUGERIDO FROM PLAGA_ENFERMEDAD "
            + "WHERE NOMBRE LIKE ? COLLATE NOCASE ORDER BY NOMBRE";
        List<AfeccionFicha> afecciones = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + filtro + "%");
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    afecciones.add(mapear(result));
                }
            }
        }
        return afecciones;
    }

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

    public Integer buscarId(String nombre, String tipo) throws SQLException {
        String sql = "SELECT ID_AFECCION FROM PLAGA_ENFERMEDAD "
            + "WHERE NOMBRE=? COLLATE NOCASE AND TIPO=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre);
            statement.setString(2, tipo);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : null;
            }
        }
    }

    public boolean existePlanta(int plantaId) throws SQLException {
        return existe("SELECT 1 FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?", plantaId);
    }

    public boolean yaAsociada(int plantaId, String nombreAfeccion)
            throws SQLException {
        String sql = "SELECT 1 FROM PLANTA_AFECCION pa "
            + "JOIN PLAGA_ENFERMEDAD a ON a.ID_AFECCION=pa.ID_AFECCION "
            + "WHERE pa.ID_PLANTA=? AND a.NOMBRE=? COLLATE NOCASE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, plantaId);
            statement.setString(2, nombreAfeccion);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public int siguienteCodigo() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) + 1 FROM PLAGA_ENFERMEDAD");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public int insertar(AfeccionFicha afeccion, String codigo) throws SQLException {
        ejecutar(
            "INSERT INTO PLAGA_ENFERMEDAD(CODIGO,NOMBRE,TIPO,SINTOMAS,"
            + "TRATAMIENTO_SUGERIDO) VALUES(?,?,?,?,?)",
            codigo, afeccion.nombre(), afeccion.tipo(), afeccion.sintomas(),
            afeccion.tratamiento());
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT last_insert_rowid()");
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("No se pudo obtener el ID de la afección");
            }
            return result.getInt(1);
        }
    }

    public void asociar(int plantaId, int afeccionId) throws SQLException {
        ejecutar("INSERT INTO PLANTA_AFECCION(ID_PLANTA,ID_AFECCION) VALUES(?,?)",
            plantaId, afeccionId);
    }

    private boolean existe(String sql, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private AfeccionFicha mapear(ResultSet result) throws SQLException {
        return new AfeccionFicha(
            result.getInt("ID_AFECCION"),
            result.getString("CODIGO"),
            result.getString("NOMBRE"),
            result.getString("TIPO"),
            result.getString("SINTOMAS"),
            result.getString("TRATAMIENTO_SUGERIDO"),
            List.of()
        );
    }
}
