package servicios;

import dao.LoteDAO;
import dao.AvanceDAO;
import dao.FotografiaDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.AvanceFicha;
import modelo.cultivo.EtapaOpcion;
import modelo.cultivo.LoteFicha;
import modelo.cultivo.LoteEstadoOpcion;
import modelo.cultivo.RegistroAvance;

/** Aplica reglas de negocio para lotes, avances, fotos y etapas de cultivo. */
public class ServicioCultivos {
    private final Connection connection;
    private final LoteDAO loteDAO;
    private final AvanceDAO avanceDAO;
    private final FotografiaDAO fotografiaDAO;
    private final Path raizImagenes;
    private final ServicioFotografias servicioFotografias;

    /** Prepara los DAO y la carpeta local donde se guardan las fotografías. */
    public ServicioCultivos(Connection connection) {
        this.connection = connection;
        this.loteDAO = new LoteDAO(connection);
        this.avanceDAO = new AvanceDAO(connection);
        this.fotografiaDAO = new FotografiaDAO(connection);
        this.raizImagenes = Paths.get(System.getProperty("user.dir"))
            .toAbsolutePath().resolve("imagenes");
        this.servicioFotografias = new ServicioFotografias(raizImagenes);
    }

    /** Lista solo los lotes que pertenecen al agricultor indicado. */
    public List<LoteFicha> listarLotes(int agricultorId) throws SQLException {
        return loteDAO.listarPorAgricultor(agricultorId);
    }

    /** Obtiene plantas disponibles para asociar a un lote. */
    public List<PlantaOpcion> listarPlantas() throws SQLException {
        return loteDAO.listarPlantas();
    }

    /** Busca lotes propios de una planta para consultar su etapa de cosecha. */
    public List<LoteEstadoOpcion> listarLotesPorPlanta(int plantaId,
            int agricultorId) throws SQLException {
        return loteDAO.listarPorPlantaYAgricultor(plantaId, agricultorId);
    }

    /** Lista los avances que pertenecen a los lotes del agricultor. */
    public List<AvanceFicha> listarAvances(int agricultorId) throws SQLException {
        return avanceDAO.listarPorAgricultor(agricultorId);
    }

    /** Obtiene los lotes que pueden recibir un avance de crecimiento. */
    public List<LoteFicha> listarLotesParaAvance(int agricultorId)
            throws SQLException {
        return loteDAO.listarPorAgricultor(agricultorId);
    }

    /** Devuelve las etapas activas que puede seleccionar el agricultor. */
    public List<EtapaOpcion> listarEtapasActivas() throws SQLException {
        return avanceDAO.listarEtapasActivas();
    }

    /** Valida la fecha, altura y etapa; guarda avance, foto y estado del lote. */
    public void registrarAvance(RegistroAvance registro, int agricultorId)
            throws Exception {
        if (registro.loteId() <= 0) {
            throw new IllegalArgumentException("Seleccione un lote");
        }
        if (registro.etapaId() <= 0) {
            throw new IllegalArgumentException("Seleccione una etapa");
        }

        LocalDate fechaObservacion;
        try {
            fechaObservacion = LocalDate.parse(limpiar(registro.fechaObservacion()));
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException(
                "Fecha de observación inválida: use el formato YYYY-MM-DD");
        }

        double altura;
        try {
            altura = Double.parseDouble(limpiar(registro.alturaPromedio()));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(
                "Altura promedio: ingrese un número válido");
        }
        if (!Double.isFinite(altura) || altura < 0.1 || altura > 500) {
            throw new IllegalArgumentException(
                "Altura promedio debe estar entre 0.1 y 500 cm");
        }

        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        Path fotografiaCopiada = null;
        try {
            String fechaSiembraTexto =
                avanceDAO.fechaSiembra(registro.loteId(), agricultorId);
            if (fechaSiembraTexto == null) {
                throw new IllegalArgumentException(
                    "El lote seleccionado no pertenece al agricultor");
            }
            LocalDate fechaSiembra = LocalDate.parse(fechaSiembraTexto);
            if (fechaObservacion.isBefore(fechaSiembra)
                    || fechaObservacion.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                    "La fecha debe estar entre la siembra y hoy");
            }
            if (!avanceDAO.etapaActiva(registro.etapaId())) {
                throw new IllegalArgumentException(
                    "La etapa fenológica seleccionada no está activa");
            }

            int avanceId = avanceDAO.insertar(
                registro.loteId(), fechaObservacion.toString(), altura,
                registro.etapaId(), LocalDateTime.now().toString());
            if (registro.fotografia() != null) {
                fotografiaCopiada = servicioFotografias.copiar(
                    registro.fotografia(), "cultivos/LS-" + registro.loteId());
                fotografiaDAO.insertarParaAvance(
                    raizImagenes, fotografiaCopiada, avanceId,
                    LocalDateTime.now().toString());
            }
            Integer etapaMasReciente =
                avanceDAO.etapaMasReciente(registro.loteId());
            if (etapaMasReciente != null) {
                avanceDAO.actualizarEtapaLote(
                    registro.loteId(), etapaMasReciente);
            }
            connection.commit();
        } catch (Exception error) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                error.addSuppressed(rollbackError);
            }
            if (fotografiaCopiada != null) {
                try {
                    Files.deleteIfExists(fotografiaCopiada);
                } catch (IOException cleanupError) {
                    error.addSuppressed(cleanupError);
                }
            }
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /** Valida y registra un lote para su propietario autenticado. */
    public void registrarLote(LoteFicha lote, int agricultorId)
            throws SQLException {
        String nombre = limpiar(lote.nombre());
        if (nombre.length() < 3 || nombre.length() > 50) {
            throw new IllegalArgumentException(
                "Nombre del lote: longitud entre 3 y 50");
        }
        if (agricultorId <= 0) {
            throw new IllegalArgumentException("Agricultor no válido");
        }
        if (lote.plantaId() <= 0) {
            throw new IllegalArgumentException("Seleccione una planta");
        }

        LocalDate fechaSiembra;
        try {
            fechaSiembra = LocalDate.parse(limpiar(lote.fechaSiembra()));
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException(
                "Fecha de siembra inválida: use el formato YYYY-MM-DD");
        }
        if (fechaSiembra.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "La fecha de siembra no puede ser futura");
        }
        if (loteDAO.nombreOcupado(agricultorId, nombre)) {
            throw new IllegalArgumentException(
                "Ya existe un lote con ese nombre para este agricultor");
        }

        LoteFicha normalizado = new LoteFicha(
            0, null, nombre, lote.plantaId(), null, fechaSiembra.toString(), "ACTIVO");
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            if (!loteDAO.existePlanta(normalizado.plantaId())) {
                throw new IllegalArgumentException(
                    "La planta seleccionada ya no existe");
            }
            String codigo = "LS-" + String.format(
                "%03d", loteDAO.siguienteCodigo());
            loteDAO.insertar(normalizado, codigo, agricultorId);
            connection.commit();
        } catch (SQLException | RuntimeException error) {
            connection.rollback();
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /** Rechaza datos ausentes y elimina espacios al inicio y final. */
    private String limpiar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Complete todos los campos");
        }
        return valor.trim();
    }
}
