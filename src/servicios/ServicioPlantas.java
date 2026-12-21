package servicios;

import dao.PlantaDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import modelo.catalogo.PlantaFicha;

/** Valida fichas y coordina el guardado transaccional del catálogo de plantas. */
public class ServicioPlantas {
    private static final Set<String> PARTES_VALIDAS =
        Set.of("HOJA", "FLOR", "RAIZ", "TALLO", "FRUTO", "SEMILLA");

    private final Connection connection;
    private final PlantaDAO dao;

    /** Prepara el DAO con la conexión compartida por la aplicación. */
    public ServicioPlantas(Connection connection) {
        this.connection = connection;
        this.dao = new PlantaDAO(connection);
    }

    /** Obtiene las fichas para presentar el catálogo. */
    public List<PlantaFicha> listar() throws SQLException {
        return dao.listar();
    }

    /** Busca una ficha para mostrarla o editarla. */
    public PlantaFicha buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    /** Valida una ficha y guarda la planta junto con sus partes aprovechables. */
    public void guardar(PlantaFicha ficha, int usuarioId)
            throws SQLException, NombreCientificoDuplicadoException {
        PlantaFicha normalizada = normalizarYValidar(ficha);
        Integer existente = dao.buscarIdPorNombreCientifico(
            normalizada.nombreCientifico(), normalizada.id());
        if (existente != null) {
            throw new NombreCientificoDuplicadoException(existente);
        }

        if (normalizada.id() > 0) {
            PlantaFicha anterior = dao.buscarPorId(normalizada.id());
            if (anterior == null) {
                throw new IllegalArgumentException("La planta seleccionada ya no existe");
            }
            if (sinCambios(anterior, normalizada)) {
                throw new SinCambiosException();
            }
        }

        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            if (normalizada.id() == 0) {
                int siguiente = dao.siguienteCodigo();
                String codigo = "PL-" + String.format("%03d", siguiente);
                int nuevoId = dao.insertar(normalizada, codigo, LocalDateTime.now().toString());
                dao.reemplazarPartes(nuevoId, normalizada.partes());
            } else {
                dao.actualizar(normalizada, LocalDateTime.now().toString(), usuarioId);
                dao.reemplazarPartes(normalizada.id(), normalizada.partes());
            }
            connection.commit();
        } catch (SQLException | RuntimeException error) {
            connection.rollback();
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /** Limpia textos y comprueba las reglas antes de guardar una ficha. */
    private PlantaFicha normalizarYValidar(PlantaFicha ficha) {
        String nombreComun = limpiar(ficha.nombreComun());
        String nombreCientifico = limpiar(ficha.nombreCientifico());
        String propiedades = limpiar(ficha.propiedadesMedicinales());
        String riego = limpiar(ficha.riego());
        String luzSolar = limpiar(ficha.luzSolar());
        String tipoSuelo = limpiar(ficha.tipoSuelo());
        String epocaCosecha = limpiar(ficha.epocaCosecha());
        String horarioCosecha = limpiar(ficha.horarioCosecha());
        String tecnicaCorte = limpiar(ficha.tecnicaCorte());

        longitud(nombreComun, 3, 50, "Nombre común");
        longitud(nombreCientifico, 3, 100, "Nombre científico");
        if (!nombreCientifico.matches("(?U)\\p{L}+\\s+\\p{L}+(?:[\\s-]+\\p{L}+)*")) {
            throw new IllegalArgumentException(
                "Nombre científico: formato Género especie");
        }
        longitud(propiedades, 10, 500, "Propiedades medicinales");
        longitud(riego, 5, 200, "Riego");
        longitud(luzSolar, 5, 200, "Luz solar");
        longitud(tipoSuelo, 5, 200, "Tipo suelo");
        longitud(epocaCosecha, 5, 200, "Época cosecha");
        longitud(horarioCosecha, 5, 200, "Horario cosecha");
        longitud(tecnicaCorte, 5, 200, "Técnica corte");

        Set<String> partes = new HashSet<>();
        for (String parte : ficha.partes()) {
            String normalizada = limpiar(parte).toUpperCase();
            if (!PARTES_VALIDAS.contains(normalizada)) {
                throw new IllegalArgumentException("Parte inválida: " + parte);
            }
            partes.add(normalizada);
        }
        if (partes.isEmpty()) {
            throw new IllegalArgumentException("Seleccione al menos una parte");
        }

        return new PlantaFicha(
            ficha.id(), ficha.codigo(), nombreComun, nombreCientifico, propiedades,
            riego, luzSolar, tipoSuelo, epocaCosecha, horarioCosecha, tecnicaCorte,
            Arrays.asList("HOJA", "FLOR", "RAIZ", "TALLO", "FRUTO", "SEMILLA")
                .stream().filter(partes::contains).toList());
    }

    /** Evita escribir cambios cuando todos los datos coinciden con la ficha actual. */
    private boolean sinCambios(PlantaFicha anterior, PlantaFicha nueva) {
        return anterior.nombreComun().equals(nueva.nombreComun())
            && anterior.nombreCientifico().equals(nueva.nombreCientifico())
            && anterior.propiedadesMedicinales().equals(nueva.propiedadesMedicinales())
            && anterior.riego().equals(nueva.riego())
            && anterior.luzSolar().equals(nueva.luzSolar())
            && anterior.tipoSuelo().equals(nueva.tipoSuelo())
            && anterior.epocaCosecha().equals(nueva.epocaCosecha())
            && anterior.horarioCosecha().equals(nueva.horarioCosecha())
            && anterior.tecnicaCorte().equals(nueva.tecnicaCorte())
            && new HashSet<>(anterior.partes()).equals(new HashSet<>(nueva.partes()));
    }

    /** Rechaza valores nulos y recorta espacios innecesarios. */
    private String limpiar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Complete todos los campos");
        }
        return valor.trim();
    }

    /** Comprueba que la longitud del campo respete el rango requerido. */
    private void longitud(String valor, int minimo, int maximo, String campo) {
        if (valor.length() < minimo || valor.length() > maximo) {
            throw new IllegalArgumentException(
                campo + ": longitud entre " + minimo + " y " + maximo);
        }
    }

    /** Error específico que permite ofrecer editar la planta duplicada. */
    public static final class NombreCientificoDuplicadoException extends Exception {
        private final int plantaExistenteId;

        /** Conserva el ID de la planta que ya usa el nombre científico. */
        public NombreCientificoDuplicadoException(int plantaExistenteId) {
            super("Nombre científico duplicado");
            this.plantaExistenteId = plantaExistenteId;
        }

        /** Devuelve la ficha existente para que el controlador pueda abrirla. */
        public int getPlantaExistenteId() {
            return plantaExistenteId;
        }
    }

    /** Señala que se intentó guardar una ficha idéntica a la existente. */
    public static final class SinCambiosException extends RuntimeException {
        /** Construye el mensaje que la vista mostrará al usuario. */
        public SinCambiosException() {
            super("No hay cambios para guardar");
        }
    }
}
