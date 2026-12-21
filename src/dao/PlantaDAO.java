package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import modelo.catalogo.PlantaFicha;

/** Ejecuta operaciones de persistencia para plantas y sus partes aprovechables. */
public class PlantaDAO extends BaseDAO {
    // La subconsulta reúne las partes relacionadas para reconstruir una ficha completa.
    private static final String SELECT_PLANTAS =
        "SELECT p.ID_PLANTA,p.CODIGO,p.NOMBRE_COMUN,p.NOMBRE_CIENTIFICO,"
        + "p.PROPIEDADES_MEDICINALES,p.RIEGO,p.LUZ_SOLAR,p.TIPO_SUELO,"
        + "p.EPOCA_COSECHA,p.HORARIO_COSECHA,p.TECNICA_CORTE,"
        + "COALESCE((SELECT group_concat(pp.PARTE, ',') FROM PLANTA_PARTE pp "
        + "WHERE pp.ID_PLANTA=p.ID_PLANTA),'') AS PARTES "
        + "FROM PLANTA_MEDICINAL p";

    /** Entrega al DAO la conexión que mantiene el servicio. */
    public PlantaDAO(Connection c) {
        super(c);
    }

    /** Lista las plantas y sus partes para presentar el catálogo completo. */
    public List<PlantaFicha> listar() throws SQLException {
        List<PlantaFicha> plantas = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                SELECT_PLANTAS + " ORDER BY p.ID_PLANTA");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                plantas.add(mapear(result));
            }
        }
        return plantas;
    }

    /** Busca una ficha concreta para mostrarla o editarla. */
    public PlantaFicha buscarPorId(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                SELECT_PLANTAS + " WHERE p.ID_PLANTA=?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapear(result) : null;
            }
        }
    }

    /** Detecta nombres científicos duplicados, excluyendo la ficha editada. */
    public Integer buscarIdPorNombreCientifico(String nombre, int excluirId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ID_PLANTA FROM PLANTA_MEDICINAL "
                + "WHERE NOMBRE_CIENTIFICO=? COLLATE NOCASE AND ID_PLANTA<>?")) {
            statement.setString(1, nombre);
            statement.setInt(2, excluirId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : null;
            }
        }
    }

    /** Calcula el próximo código legible de la planta. */
    public int siguienteCodigo() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) + 1 FROM PLANTA_MEDICINAL");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    /** Inserta una planta nueva y devuelve su ID para guardar sus partes. */
    public int insertar(PlantaFicha planta, String codigo, String fechaCreacion)
            throws SQLException {
        ejecutar(
            "INSERT INTO PLANTA_MEDICINAL(CODIGO,NOMBRE_COMUN,NOMBRE_CIENTIFICO,"
            + "PROPIEDADES_MEDICINALES,RIEGO,LUZ_SOLAR,TIPO_SUELO,EPOCA_COSECHA,"
            + "HORARIO_COSECHA,TECNICA_CORTE,FECHA_CREACION) "
            + "VALUES(?,?,?,?,?,?,?,?,?,?,?)",
            codigo, planta.nombreComun(), planta.nombreCientifico(),
            planta.propiedadesMedicinales(), planta.riego(), planta.luzSolar(),
            planta.tipoSuelo(), planta.epocaCosecha(), planta.horarioCosecha(),
            planta.tecnicaCorte(), fechaCreacion);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT last_insert_rowid()");
             ResultSet result = statement.executeQuery()) {
            // Se necesita el ID nuevo para guardar las partes en PLANTA_PARTE.
            if (!result.next()) {
                throw new SQLException("No se pudo obtener el ID de la planta creada");
            }
            return result.getInt(1);
        }
    }

    /** Actualiza la ficha existente y registra quién hizo el cambio. */
    public void actualizar(PlantaFicha planta, String fechaModificacion, int usuarioId)
            throws SQLException {
        ejecutar(
            "UPDATE PLANTA_MEDICINAL SET NOMBRE_COMUN=?,NOMBRE_CIENTIFICO=?,"
            + "PROPIEDADES_MEDICINALES=?,RIEGO=?,LUZ_SOLAR=?,TIPO_SUELO=?,"
            + "EPOCA_COSECHA=?,HORARIO_COSECHA=?,TECNICA_CORTE=?,"
            + "FECHA_MODIFICACION=?,ID_USUARIO_MODIFICACION=? WHERE ID_PLANTA=?",
            planta.nombreComun(), planta.nombreCientifico(),
            planta.propiedadesMedicinales(), planta.riego(), planta.luzSolar(),
            planta.tipoSuelo(), planta.epocaCosecha(), planta.horarioCosecha(),
            planta.tecnicaCorte(), fechaModificacion, usuarioId, planta.id());
    }

    /** Reemplaza el conjunto de partes aprovechables de la planta. */
    public void reemplazarPartes(int plantaId, List<String> partes) throws SQLException {
        // ServicioPlantas envuelve el borrado y las nuevas filas en una transacción.
        ejecutar("DELETE FROM PLANTA_PARTE WHERE ID_PLANTA=?", plantaId);
        for (String parte : partes) {
            ejecutar("INSERT INTO PLANTA_PARTE(ID_PLANTA,PARTE) VALUES(?,?)",
                plantaId, parte);
        }
    }

    /** Convierte una fila SQL y sus partes asociadas en una ficha de planta. */
    private PlantaFicha mapear(ResultSet result) throws SQLException {
        String partes = result.getString("PARTES");
        List<String> listaPartes = partes == null || partes.isEmpty()
            ? List.of()
            : Arrays.asList(partes.split(","));
        return new PlantaFicha(
            result.getInt("ID_PLANTA"),
            result.getString("CODIGO"),
            result.getString("NOMBRE_COMUN"),
            result.getString("NOMBRE_CIENTIFICO"),
            result.getString("PROPIEDADES_MEDICINALES"),
            result.getString("RIEGO"),
            result.getString("LUZ_SOLAR"),
            result.getString("TIPO_SUELO"),
            result.getString("EPOCA_COSECHA"),
            result.getString("HORARIO_COSECHA"),
            result.getString("TECNICA_CORTE"),
            listaPartes
        );
    }
}
