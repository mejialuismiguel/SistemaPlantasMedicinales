package servicios;

import dao.AfeccionDAO;
import dao.DiagnosticoDAO;
import dao.FotografiaDAO;
import dao.LoteDAO;
import dao.NotificacionDAO;
import dao.SolicitudDiagnosticoDAO;
import dao.SolicitudEvidenciaDAO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.catalogo.AfeccionOpcion;
import modelo.cultivo.LoteFicha;
import modelo.diagnostico.DetalleSolicitudDiagnostico;
import modelo.diagnostico.RegistroDiagnostico;
import modelo.diagnostico.RegistroRespuestaEvidencia;
import modelo.diagnostico.RegistroSolicitudDiagnostico;
import modelo.diagnostico.SolicitudDiagnosticoFicha;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;

/** Coordina solicitudes, diagnósticos, evidencias, fotografías y notificaciones. */
public class ServicioDiagnosticos {
    private final Connection connection;
    private final SolicitudDiagnosticoDAO solicitudDAO;
    private final SolicitudEvidenciaDAO evidenciaDAO;
    private final DiagnosticoDAO diagnosticoDAO;
    private final AfeccionDAO afeccionDAO;
    private final LoteDAO loteDAO;
    private final FotografiaDAO fotografiaDAO;
    private final NotificacionDAO notificacionDAO;
    private final Path raizImagenes;
    private final ServicioFotografias servicioFotografias;

    /** Prepara las operaciones de diagnóstico y la ubicación de las imágenes. */
    public ServicioDiagnosticos(Connection connection) {
        this.connection = connection;
        this.solicitudDAO = new SolicitudDiagnosticoDAO(connection);
        this.evidenciaDAO = new SolicitudEvidenciaDAO(connection);
        this.diagnosticoDAO = new DiagnosticoDAO(connection);
        this.afeccionDAO = new AfeccionDAO(connection);
        this.loteDAO = new LoteDAO(connection);
        this.fotografiaDAO = new FotografiaDAO(connection);
        this.notificacionDAO = new NotificacionDAO(connection);
        this.raizImagenes = Paths.get(System.getProperty("user.dir"))
            .toAbsolutePath().normalize().resolve("imagenes");
        this.servicioFotografias = new ServicioFotografias(raizImagenes);
    }

    /** Devuelve únicamente los lotes que pertenecen al agricultor indicado. */
    public List<LoteFicha> listarLotesAgricultor(int agricultorId)
            throws SQLException {
        return loteDAO.listarPorAgricultor(agricultorId);
    }

    /** Comprueba si el lote ya tiene una solicitud pendiente. */
    public boolean existeSolicitudPendiente(int lote) throws SQLException {
        return solicitudDAO.existePendiente(lote);
    }

    /** Lista las solicitudes pendientes que deben atender los agrónomos. */
    public List<SolicitudDiagnosticoFicha> listarPendientes()
            throws SQLException {
        return solicitudDAO.listarPendientes();
    }

    /** Recupera una solicitud solo si aún está pendiente de atención. */
    public SolicitudDiagnosticoPendiente obtenerPendiente(int solicitudId)
            throws SQLException {
        return solicitudDAO.obtenerPendiente(solicitudId)
            .orElseThrow(() -> new IllegalArgumentException(
                "La solicitud ya no está pendiente o no existe"));
    }

    /** Limita las afecciones disponibles a las asociadas a la planta del lote. */
    public List<AfeccionOpcion> listarAfeccionesParaSolicitud(
            int solicitudId) throws SQLException {
        SolicitudDiagnosticoPendiente solicitud = obtenerPendiente(solicitudId);
        return afeccionDAO.listarPorPlanta(solicitud.plantaId());
    }

    /** Guarda el diagnóstico, cambia el estado y notifica al agricultor juntos. */
    public void emitirDiagnostico(int solicitudId, int agronomoId,
            RegistroDiagnostico registro) throws Exception {
        if (solicitudId <= 0 || agronomoId <= 0 || registro.afeccionId() <= 0) {
            throw new IllegalArgumentException("Seleccione solicitud y afección");
        }
        String descripcion = limpiarCampo(
            registro.descripcion(), "el diagnóstico");
        String tratamiento = limpiarCampo(
            registro.tratamiento(), "el tratamiento");
        validarLongitud(descripcion, 10, 1000, "Diagnóstico");
        validarLongitud(tratamiento, 10, 1000, "Tratamiento");

        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            SolicitudDiagnosticoPendiente solicitud =
                obtenerPendiente(solicitudId);
            if (!afeccionDAO.estaAsociada(
                    solicitud.plantaId(), registro.afeccionId())) {
                throw new IllegalArgumentException(
                    "La afección no está asociada con la planta del lote");
            }
            if (diagnosticoDAO.existeParaSolicitud(solicitudId)) {
                throw new IllegalArgumentException(
                    "La solicitud ya tiene un diagnóstico");
            }

            String fecha = LocalDateTime.now().toString();
            diagnosticoDAO.insertar(
                solicitudId, agronomoId, registro.afeccionId(),
                descripcion, tratamiento, fecha);
            if (solicitudDAO.marcarDiagnosticada(solicitudId) != 1) {
                throw new IllegalArgumentException(
                    "La solicitud ya fue atendida");
            }
            int agricultorId = solicitudDAO.agricultorDeSolicitud(solicitudId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No se encontró el agricultor de la solicitud"));
            notificacionDAO.insertar(
                agricultorId, solicitudId, "DIAGNOSTICADA",
                "Diagnóstico disponible para SD-" + solicitudId, fecha);
            connection.commit();
        } catch (Exception error) {
            revertir(error);
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /** Registra la petición de evidencia, cambia el estado y avisa al agricultor. */
    public void solicitarMasEvidencia(int solicitudId, int agronomoId,
            String nota) throws Exception {
        if (solicitudId <= 0 || agronomoId <= 0) {
            throw new IllegalArgumentException("Solicitud o agrónomo no válido");
        }
        String notaLimpia = limpiarCampo(nota, "la nota");
        validarLongitud(notaLimpia, 10, 300, "Nota");

        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            obtenerPendiente(solicitudId);
            String fecha = LocalDateTime.now().toString();
            evidenciaDAO.insertarSolicitud(
                solicitudId, agronomoId, notaLimpia, fecha);
            if (solicitudDAO.marcarRequiereInformacion(solicitudId) != 1) {
                throw new IllegalArgumentException(
                    "La solicitud ya fue atendida");
            }
            int agricultorId = solicitudDAO.agricultorDeSolicitud(solicitudId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No se encontró el agricultor de la solicitud"));
            notificacionDAO.insertar(
                agricultorId, solicitudId, "REQUIERE_INFORMACION",
                notaLimpia, fecha);
            connection.commit();
        } catch (Exception error) {
            revertir(error);
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /** Indica si el agricultor ya respondió a una petición de evidencia. */
    public boolean evidenciaYaRespondida(int id) throws SQLException {
        return evidenciaDAO.estaRespondida(id);
    }

    /** Lista las solicitudes del agricultor para mantener sus datos privados. */
    public List<SolicitudDiagnosticoFicha> listarSolicitudes(
            int agricultorId) throws SQLException {
        return solicitudDAO.listarParaAgricultor(agricultorId);
    }

    /** Recupera el detalle solo si la solicitud pertenece a ese agricultor. */
    public DetalleSolicitudDiagnostico obtenerDetalleSolicitud(
            int solicitudId, int agricultorId) throws SQLException {
        return solicitudDAO.detalleParaAgricultor(solicitudId, agricultorId)
            .orElseThrow(() -> new IllegalArgumentException(
                "La solicitud no existe o no pertenece al agricultor"));
    }

    /** Guarda fotos y comentario, devuelve la solicitud a pendiente y notifica. */
    public void responderEvidencia(int solicitudId,
            RegistroRespuestaEvidencia respuesta, int agricultorId)
            throws Exception {
        if (agricultorId <= 0) {
            throw new IllegalArgumentException("Agricultor no válido");
        }
        if (respuesta.fotografias().isEmpty()
                || respuesta.fotografias().size() > 5) {
            throw new IllegalArgumentException(
                "Adjunte entre 1 y 5 fotografías");
        }

        String comentario = respuesta.comentario() == null
            || respuesta.comentario().trim().isEmpty()
                ? null : respuesta.comentario().trim();
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        List<Path> fotografiasCopiadas = new ArrayList<>();
        try {
            DetalleSolicitudDiagnostico detalle = obtenerDetalleSolicitud(
                solicitudId, agricultorId);
            if (!"REQUIERE_INFORMACION".equals(detalle.estado())) {
                throw new IllegalArgumentException(
                    "La solicitud no requiere información adicional");
            }
            Integer evidenciaId = detalle.evidenciaPendienteId();
            if (evidenciaId == null) {
                throw new IllegalStateException(
                    "No se encontró una petición de evidencia pendiente");
            }

            String fecha = LocalDateTime.now().toString();
            for (Path fotografia : respuesta.fotografias()) {
                Path copiada = servicioFotografias.copiar(
                    fotografia, "diagnosticos/SD-" + solicitudId
                        + "/adicional-" + evidenciaId);
                fotografiasCopiadas.add(copiada);
                fotografiaDAO.insertarParaEvidencia(
                    raizImagenes, copiada, evidenciaId, fecha);
            }
            if (evidenciaDAO.registrarRespuesta(
                    evidenciaId, fecha, comentario) != 1) {
                throw new IllegalArgumentException(
                    "La petición de evidencia ya fue respondida");
            }
            if (solicitudDAO.actualizarAPendiente(
                    solicitudId, agricultorId) != 1) {
                throw new IllegalArgumentException(
                    "No se pudo actualizar el estado de la solicitud");
            }
            for (int agronomoId : notificacionDAO.usuariosPorRol("AGRONOMO")) {
                notificacionDAO.insertar(
                    agronomoId, solicitudId, "EVIDENCIA_RECIBIDA",
                    "Evidencia adicional recibida SD-" + solicitudId, fecha);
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

    /** Valida y registra una solicitud y sus fotos/notificaciones de forma atómica. */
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

    /** Comprueba que el texto exista antes de usarlo como síntoma. */
    private String limpiar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Describa los síntomas");
        }
        return valor.trim();
    }

    /** Normaliza un campo obligatorio y da un mensaje específico si falta. */
    private String limpiarCampo(String valor, String nombreCampo) {
        if (valor == null) {
            throw new IllegalArgumentException("Complete " + nombreCampo);
        }
        return valor.trim();
    }

    /** Aplica límites de longitud a textos que se guardarán en la base. */
    private void validarLongitud(String valor, int minimo, int maximo,
            String campo) {
        if (valor.length() < minimo || valor.length() > maximo) {
            throw new IllegalArgumentException(
                campo + ": longitud entre " + minimo + " y " + maximo);
        }
    }

    /** Deshace los cambios SQL sin ocultar el error que inició el rollback. */
    private void revertir(Exception error) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            error.addSuppressed(rollbackError);
        }
    }
}
