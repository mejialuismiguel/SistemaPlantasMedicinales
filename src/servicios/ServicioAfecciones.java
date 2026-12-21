package servicios;

import dao.AfeccionDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import modelo.catalogo.AfeccionFicha;
import modelo.catalogo.PlantaOpcion;

/** Aplica las reglas de negocio al catálogo y sus asociaciones con plantas. */
public class ServicioAfecciones {
    private final Connection connection;
    private final AfeccionDAO dao;

    /** Prepara el DAO que realizará las consultas de afecciones. */
    public ServicioAfecciones(Connection connection) {
        this.connection = connection;
        this.dao = new AfeccionDAO(connection);
    }

    /** Obtiene el catálogo para que el controlador lo muestre. */
    public List<AfeccionFicha> listar() throws SQLException {
        return dao.listar();
    }

    /** Busca por nombre después de quitar espacios sobrantes al filtro. */
    public List<AfeccionFicha> buscarPorNombre(String filtro) throws SQLException {
        return dao.buscarPorNombre(filtro.trim());
    }

    /** Devuelve las plantas disponibles para relacionarlas con una afección. */
    public List<PlantaOpcion> listarPlantas() throws SQLException {
        return dao.listarPlantas();
    }

    /** Valida y guarda la afección y sus relaciones en una sola transacción. */
    public void registrar(AfeccionFicha ficha) throws SQLException {
        AfeccionFicha normalizada = normalizarYValidar(ficha);
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            for (int plantaId : normalizada.plantas()) {
                if (!dao.existePlanta(plantaId)) {
                    throw new IllegalArgumentException(
                        "La planta seleccionada ya no existe: " + plantaId);
                }
                if (dao.yaAsociada(plantaId, normalizada.nombre())) {
                    throw new IllegalArgumentException(
                        "La afección ya está asociada con la planta "
                        + plantaId);
                }
            }

            Integer afeccionId = dao.buscarId(
                normalizada.nombre(), normalizada.tipo());
            if (afeccionId == null) {
                String codigo = "PE-" + String.format(
                    "%03d", dao.siguienteCodigo());
                afeccionId = dao.insertar(normalizada, codigo);
            }
            for (int plantaId : normalizada.plantas()) {
                dao.asociar(plantaId, afeccionId);
            }
            connection.commit();
        } catch (SQLException | RuntimeException error) {
            connection.rollback();
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /** Normaliza los textos y comprueba reglas antes de escribir en la base. */
    private AfeccionFicha normalizarYValidar(AfeccionFicha ficha) {
        String nombre = limpiar(ficha.nombre());
        String tipo = limpiar(ficha.tipo()).toUpperCase(Locale.ROOT);
        String sintomas = limpiar(ficha.sintomas());
        String tratamiento = limpiar(ficha.tratamiento());

        longitud(nombre, 3, 60, "Nombre");
        longitud(sintomas, 10, 500, "Síntomas");
        longitud(tratamiento, 10, 500, "Tratamiento");
        if (!tipo.equals("PLAGA") && !tipo.equals("ENFERMEDAD")) {
            throw new IllegalArgumentException(
                "Tipo inválido: seleccione PLAGA o ENFERMEDAD");
        }

        Set<Integer> plantas = new LinkedHashSet<>(ficha.plantas());
        if (plantas.isEmpty()) {
            throw new IllegalArgumentException(
                "Seleccione al menos una planta afectada");
        }
        return new AfeccionFicha(
            0, null, nombre, tipo, sintomas, tratamiento, List.copyOf(plantas));
    }

    private String limpiar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Complete todos los campos");
        }
        return valor.trim();
    }

    private void longitud(String valor, int minimo, int maximo, String campo) {
        if (valor.length() < minimo || valor.length() > maximo) {
            throw new IllegalArgumentException(
                campo + ": longitud entre " + minimo + " y " + maximo);
        }
    }
}
