package servicios;

import dao.FotografiaDAO;
import dao.LoteDAO;
import dao.NotificacionDAO;
import dao.SolicitudDiagnosticoDAO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import modelo.cultivo.LoteFicha;
import modelo.diagnostico.RegistroSolicitudDiagnostico;

public class ServicioDiagnosticos {
    private final Connection connection;
    private final SolicitudDiagnosticoDAO solicitudDAO;
    private final LoteDAO loteDAO;
    private final FotografiaDAO fotografiaDAO;
    private final NotificacionDAO notificacionDAO;
    private final Path raizImagenes;
    private final ServicioFotografias servicioFotografias;

    public ServicioDiagnosticos(Connection connection) {
        this.connection = connection;
        this.solicitudDAO = new SolicitudDiagnosticoDAO(connection);
        this.loteDAO = new LoteDAO(connection);
        this.fotografiaDAO = new FotografiaDAO(connection);
        this.notificacionDAO = new NotificacionDAO(connection);
        this.raizImagenes = Paths.get(System.getProperty("user.dir"))
            .toAbsolutePath().normalize().resolve("imagenes");
        this.servicioFotografias = new ServicioFotografias(raizImagenes);
    }

    public List<LoteFicha> listarLotesAgricultor(int agricultorId)
            throws SQLException {
        return loteDAO.listarPorAgricultor(agricultorId);
    }

    public boolean existeSolicitudPendiente(int lote) throws SQLException {
        return solicitudDAO.existePendiente(lote);
    }

    public boolean evidenciaYaRespondida(int id) throws SQLException {
        return !solicitudDAO.consultar(
            "SELECT 1 FROM SOLICITUD_EVIDENCIA "
            + "WHERE ID_SOLICITUD_EVIDENCIA=? AND FECHA_RESPUESTA IS NOT NULL",
            id).isEmpty();
    }

    public void registrarSolicitud(RegistroSolicitudDiagnostico solicitud,
            int agricultorId) throws Exception {
        String sintomas = limpiar(solicitud.sintomas());
        if (sintomas.length() < 10 || sintomas.length() > 500) {
            throw new IllegalArgumentException(
                "Síntomas: longitud entre 10 y 500");
        }
        if (agricultorId <= 0) {
            throw new IllegalArgumentException("Agricultor no válido");
        }
        if (solicitud.loteId() <= 0) {
            throw new IllegalArgumentException("Seleccione un lote");
        }
        if (solicitud.fotografias().isEmpty()
                || solicitud.fotografias().size() > 5) {
            throw new IllegalArgumentException(
                "Adjunte entre 1 y 5 fotografías");
        }

        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        List<Path> fotografiasCopiadas = new ArrayList<>();
        try {
            if (!loteDAO.existeParaAgricultor(
                    solicitud.loteId(), agricultorId)) {
                throw new IllegalArgumentException(
                    "El lote seleccionado no pertenece al agricultor");
            }
            if (solicitudDAO.existePendiente(solicitud.loteId())) {
                throw new IllegalArgumentException(
                    "Ya existe una solicitud pendiente para este lote");
            }

            String codigo = "SD-" + String.format(
                "%03d", solicitudDAO.siguienteCodigo());
            String fecha = LocalDateTime.now().toString();
            int solicitudId = solicitudDAO.insertar(
                codigo, solicitud.loteId(), sintomas, fecha);
            for (Path fotografia : solicitud.fotografias()) {
                Path copiada = servicioFotografias.copiar(
                    fotografia, "diagnosticos/SD-" + solicitudId);
                fotografiasCopiadas.add(copiada);
                fotografiaDAO.insertarParaSolicitud(
                    raizImagenes, copiada, solicitudId, fecha);
            }
            for (int agronomoId : notificacionDAO.usuariosPorRol("AGRONOMO")) {
                notificacionDAO.insertar(
                    agronomoId, solicitudId, "NUEVA_SOLICITUD",
                    "Nueva solicitud " + codigo, fecha);
            }
            connection.commit();
        } catch (Exception error) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                error.addSuppressed(rollbackError);
            }
            for (Path fotografia : fotografiasCopiadas) {
                try {
                    Files.deleteIfExists(fotografia);
                } catch (IOException cleanupError) {
                    error.addSuppressed(cleanupError);
                }
            }
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    private String limpiar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Describa los síntomas");
        }
        return valor.trim();
    }
}
