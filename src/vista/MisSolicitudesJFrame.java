package vista;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import modelo.diagnostico.DetalleSolicitudDiagnostico;
import modelo.diagnostico.RegistroRespuestaEvidencia;
import modelo.diagnostico.SolicitudDiagnosticoFicha;

/** Vista para consultar solicitudes y responder peticiones de evidencia. */
public class MisSolicitudesJFrame extends JPanel {
    private final Connection conexion;
    private final int agricultorId;
    private final DefaultTableModel modelo;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public MisSolicitudesJFrame() {
        this(null, 0);
    }

    /** Prepara la bandeja y carga solicitudes cuando existe una conexión. */
    public MisSolicitudesJFrame(Connection conexion, int agricultorId) {
        this.conexion = conexion;
        this.agricultorId = agricultorId;
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        if (conexion != null) {
            try {
                cargarSolicitudes();
            } catch (SQLException error) {
                mostrarError("No se pudieron cargar las solicitudes: "
                    + error.getMessage());
            }
        }
    }

    /** Muestra únicamente las solicitudes del agricultor autenticado. */
    public void mostrarSolicitudes(List<SolicitudDiagnosticoFicha> solicitudes) {
        modelo.setRowCount(0);
        for (SolicitudDiagnosticoFicha solicitud : solicitudes) {
            modelo.addRow(new Object[]{
                solicitud.id(), solicitud.codigo(), solicitud.nombreLote(),
                solicitud.estado(), solicitud.fechaSolicitud()
            });
        }
    }

    private void cargarSolicitudes() throws SQLException {
        List<SolicitudDiagnosticoFicha> solicitudes = new ArrayList<>();
        String consulta = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.ESTADO,"
            + "s.FECHA_SOLICITUD FROM SOLICITUD_DIAGNOSTICO s "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
            + "WHERE l.ID_AGRICULTOR=? ORDER BY s.FECHA_SOLICITUD DESC";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, agricultorId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    solicitudes.add(new SolicitudDiagnosticoFicha(
                        resultado.getInt("ID_SOLICITUD"),
                        resultado.getString("CODIGO"),
                        resultado.getString("NOMBRE"),
                        resultado.getString("ESTADO"),
                        resultado.getString("FECHA_SOLICITUD")));
                }
            }
        }
        mostrarSolicitudes(solicitudes);
    }

    /** Consulta y muestra el detalle de la solicitud seleccionada del agricultor. */
    private void verEstadoActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_verEstadoActionPerformed
        OptionalInt seleccion = solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            DetalleSolicitudDiagnostico detalle =
                detalleParaAgricultor(seleccion.getAsInt());
            if (detalle == null) {
                mostrarError("La solicitud no existe o no pertenece al agricultor");
                cargarSolicitudes();
                return;
            }
            mostrarDetalle(detalle);
        } catch (SQLException error) {
            mostrarError("No se pudo consultar la solicitud: "
                + error.getMessage());
        }
    }//GEN-LAST:event_verEstadoActionPerformed

    /**
     * Verifica propietario y estado, recoge la evidencia y la guarda antes de
     * recargar las solicitudes del agricultor.
     */
    private void responderActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_responderActionPerformed
        OptionalInt seleccion = solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            DetalleSolicitudDiagnostico detalle =
                detalleParaAgricultor(seleccion.getAsInt());
            if (detalle == null) {
                mostrarError("La solicitud no existe o no pertenece al agricultor");
                cargarSolicitudes();
                return;
            }
            if (!"REQUIERE_INFORMACION".equals(detalle.estado())) {
                mostrarError(
                    "La solicitud seleccionada no requiere evidencia adicional");
                return;
            }
            Optional<RegistroRespuestaEvidencia> respuesta =
                solicitarRespuesta(detalle);
            if (respuesta.isEmpty()) {
                return;
            }
            RegistroRespuestaEvidencia registro = respuesta.get();
            if (agricultorId <= 0) {
                throw new IllegalArgumentException("Agricultor no válido");
            }
            if (registro.fotografias().isEmpty()
                    || registro.fotografias().size() > 5) {
                throw new IllegalArgumentException(
                    "Adjunte entre 1 y 5 fotografías");
            }
            String comentario = registro.comentario() == null
                    || registro.comentario().trim().isEmpty()
                ? null : registro.comentario().trim();
            guardarRespuesta(detalle.id(), registro.fotografias(), comentario);
            cargarSolicitudes();
            mostrarMensaje("Evidencia enviada correctamente");
        } catch (SQLException | IOException | IllegalArgumentException
                | IllegalStateException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo enviar la evidencia" : error.getMessage());
        }
    }//GEN-LAST:event_responderActionPerformed

    private DetalleSolicitudDiagnostico detalleParaAgricultor(int solicitudId)
            throws SQLException {
        String consulta = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.ESTADO,"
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
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, solicitudId);
            sentencia.setInt(2, agricultorId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }
                int idEvidencia = resultado.getInt("ID_SOLICITUD_EVIDENCIA");
                Integer evidenciaPendienteId = resultado.wasNull()
                    ? null : idEvidencia;
                return new DetalleSolicitudDiagnostico(
                    resultado.getInt("ID_SOLICITUD"),
                    resultado.getString("CODIGO"),
                    resultado.getString("NOMBRE"),
                    resultado.getString("ESTADO"),
                    resultado.getString("DESCRIPCION_SINTOMAS"),
                    resultado.getString("FECHA_SOLICITUD"),
                    resultado.getString("AFECCION"),
                    resultado.getString("DESCRIPCION_DIAGNOSTICO"),
                    resultado.getString("TRATAMIENTO"),
                    resultado.getString("FECHA_DIAGNOSTICO"),
                    evidenciaPendienteId,
                    resultado.getString("NOTA"));
            }
        }
    }

    private void guardarRespuesta(int solicitudId, List<Path> fotografias,
            String comentario) throws SQLException, IOException {
        // Respuesta, archivos, estado y notificaciones deben quedar consistentes.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        List<Path> fotografiasCopiadas = new ArrayList<>();
        try {
            DetalleSolicitudDiagnostico detalle =
                detalleParaAgricultor(solicitudId);
            if (detalle == null
                    || !"REQUIERE_INFORMACION".equals(detalle.estado())) {
                throw new IllegalArgumentException(
                    "La solicitud no requiere información adicional");
            }
            Integer evidenciaId = detalle.evidenciaPendienteId();
            if (evidenciaId == null) {
                throw new IllegalStateException(
                    "No se encontró una petición de evidencia pendiente");
            }

            String fecha = LocalDateTime.now().toString();
            for (Path fotografia : fotografias) {
                Path copiada = copiarFotografia(
                    fotografia, "diagnosticos/SD-" + solicitudId
                        + "/adicional-" + evidenciaId);
                fotografiasCopiadas.add(copiada);
                guardarMetadatosFotografia(copiada, fecha, evidenciaId);
            }
            try (PreparedStatement actualizar = conexion.prepareStatement(
                    "UPDATE SOLICITUD_EVIDENCIA SET FECHA_RESPUESTA=?,"
                    + "COMENTARIO_RESPUESTA=? WHERE ID_SOLICITUD_EVIDENCIA=? "
                    + "AND FECHA_RESPUESTA IS NULL")) {
                actualizar.setString(1, fecha);
                actualizar.setString(2, comentario);
                actualizar.setInt(3, evidenciaId);
                if (actualizar.executeUpdate() != 1) {
                    throw new IllegalArgumentException(
                        "La petición de evidencia ya fue respondida");
                }
            }
            String actualizarSolicitud = "UPDATE SOLICITUD_DIAGNOSTICO "
                + "SET ESTADO='PENDIENTE' WHERE ID_SOLICITUD=? "
                + "AND ESTADO='REQUIERE_INFORMACION' AND EXISTS "
                + "(SELECT 1 FROM LOTE_SIEMBRA l "
                + "WHERE l.ID_LOTE=SOLICITUD_DIAGNOSTICO.ID_LOTE "
                + "AND l.ID_AGRICULTOR=?)";
            try (PreparedStatement actualizar =
                    conexion.prepareStatement(actualizarSolicitud)) {
                actualizar.setInt(1, solicitudId);
                actualizar.setInt(2, agricultorId);
                if (actualizar.executeUpdate() != 1) {
                    throw new IllegalArgumentException(
                        "No se pudo actualizar el estado de la solicitud");
                }
            }
            List<Integer> agronomos = listarAgronomos();
            for (int agronomoId : agronomos) {
                try (PreparedStatement insertar = conexion.prepareStatement(
                        "INSERT INTO NOTIFICACION(ID_USUARIO_DESTINO,"
                        + "ID_SOLICITUD,TIPO,MENSAJE,FECHA_CREACION) "
                        + "VALUES(?,?,?,?,?)")) {
                    insertar.setInt(1, agronomoId);
                    insertar.setInt(2, solicitudId);
                    insertar.setString(3, "EVIDENCIA_RECIBIDA");
                    insertar.setString(4,
                        "Evidencia adicional recibida SD-" + solicitudId);
                    insertar.setString(5, fecha);
                    insertar.executeUpdate();
                }
            }
            conexion.commit();
        } catch (SQLException | IOException | RuntimeException error) {
            try {
                conexion.rollback();
            } catch (SQLException errorReversion) {
                error.addSuppressed(errorReversion);
            }
            for (Path fotografia : fotografiasCopiadas) {
                try {
                    Files.deleteIfExists(fotografia);
                } catch (IOException errorBorrado) {
                    error.addSuppressed(errorBorrado);
                }
            }
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private List<Integer> listarAgronomos() throws SQLException {
        List<Integer> usuarios = new ArrayList<>();
        try (PreparedStatement consulta = conexion.prepareStatement(
                "SELECT ID_USUARIO FROM USUARIO WHERE ROL=?")) {
            consulta.setString(1, "AGRONOMO");
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    usuarios.add(resultado.getInt(1));
                }
            }
        }
        return usuarios;
    }

    private Path copiarFotografia(Path origen, String subdirectorio)
            throws IOException {
        String nombre = origen.getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        if (punto < 0 || punto == nombre.length() - 1) {
            throw new IllegalArgumentException("La fotografía no tiene extensión");
        }
        String extension = nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
        if (!List.of("jpg", "jpeg", "png").contains(extension)) {
            throw new IllegalArgumentException("Formato inválido");
        }
        long tamano = Files.size(origen);
        if (tamano <= 0 || tamano > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Máximo 5 MB");
        }
        Path raizImagenes = Paths.get(System.getProperty("user.dir"))
            .toAbsolutePath().normalize().resolve("imagenes");
        Path directorio = raizImagenes.resolve(subdirectorio).normalize();
        if (!directorio.startsWith(raizImagenes)) {
            throw new IllegalArgumentException("Ruta inválida");
        }
        Files.createDirectories(directorio);
        return Files.copy(origen,
            directorio.resolve(UUID.randomUUID() + "." + extension));
    }

    private void guardarMetadatosFotografia(Path archivo, String fecha,
            int evidenciaId) throws SQLException, IOException {
        Path raizImagenes = Paths.get(System.getProperty("user.dir"))
            .toAbsolutePath().normalize().resolve("imagenes");
        String nombre = archivo.getFileName().toString();
        String extension = nombre.substring(nombre.lastIndexOf('.') + 1)
            .toUpperCase(Locale.ROOT);
        String rutaRelativa = raizImagenes.relativize(archivo).toString()
            .replace('\\', '/');
        try (PreparedStatement insertar = conexion.prepareStatement(
                "INSERT INTO FOTOGRAFIA(NOMBRE_ARCHIVO,RUTA_RELATIVA,FORMATO,"
                + "TAMANO_BYTES,FECHA_REGISTRO,ID_SOLICITUD_EVIDENCIA) "
                + "VALUES(?,?,?,?,?,?)")) {
            insertar.setString(1, nombre);
            insertar.setString(2, rutaRelativa);
            insertar.setString(3, extension);
            insertar.setLong(4, Files.size(archivo));
            insertar.setString(5, fecha);
            insertar.setInt(6, evidenciaId);
            insertar.executeUpdate();
        }
    }

    /** Devuelve el identificador de la fila seleccionada o avisa si falta. */
    public OptionalInt solicitudSeleccionada() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            mostrarError("Seleccione una solicitud");
            return OptionalInt.empty();
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return OptionalInt.of((Integer) modelo.getValueAt(filaModelo, 0));
    }

    /** Explica el resultado o el estado actual de una solicitud al agricultor. */
    public void mostrarDetalle(DetalleSolicitudDiagnostico detalle) {
        String mensaje;
        if ("DIAGNOSTICADA".equals(detalle.estado())) {
            mensaje = "Lote: " + detalle.nombreLote()
                + "\nSíntomas: " + detalle.sintomas()
                + "\nAfección: " + detalle.afeccion()
                + "\nDiagnóstico: " + detalle.descripcionDiagnostico()
                + "\nTratamiento: " + detalle.tratamiento()
                + "\nFecha: " + detalle.fechaDiagnostico();
        } else if ("REQUIERE_INFORMACION".equals(detalle.estado())) {
            mensaje = "La solicitud requiere evidencia adicional."
                + (detalle.notaEvidencia() == null ? ""
                    : "\nNota del agrónomo: " + detalle.notaEvidencia())
                + "\nUse «Responder evidencia» para continuar.";
        } else {
            mensaje = "Su solicitud está en revisión.\nEstado: "
                + detalle.estado();
        }
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Solicitud " + detalle.codigo());
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /**
     * Muestra la nota del agrónomo, recoge un comentario opcional y abre el
     * selector de fotografías. Cancelar cualquiera de los pasos no responde
     * la solicitud.
     */
    public Optional<RegistroRespuestaEvidencia> solicitarRespuesta(
            DetalleSolicitudDiagnostico detalle) {
        if (detalle.notaEvidencia() == null) {
            mostrarError("No se encontró la nota pendiente del agrónomo");
            return Optional.empty();
        }

        ResponderSolicitudJDialog formulario =
            new ResponderSolicitudJDialog(this);
        formulario.configurar(detalle);
        formulario.setTitle("Responder solicitud " + detalle.codigo());
        formulario.setVisible(true);

        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }

        JFileChooser selectorFotografias = new JFileChooser();
        selectorFotografias.setMultiSelectionEnabled(true);
        if (selectorFotografias.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return Optional.empty();
        }
        List<Path> fotografias = Arrays.stream(
                selectorFotografias.getSelectedFiles())
            .map(archivo -> archivo.toPath())
            .toList();
        return Optional.of(new RegistroRespuestaEvidencia(
            formulario.comentarioIngresado(), fotografias));
    }

    /** Confirma que la operación solicitada terminó correctamente. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Muestra errores relacionados con las solicitudes del usuario. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Mis solicitudes");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();
        scrollTabla = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        botones = new javax.swing.JPanel();
        verEstado = new javax.swing.JButton();
        responder = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        titulo.setText("Mis solicitudes de diagnóstico");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Solicitud", "Lote", "Estado", "Fecha"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tabla.setAutoCreateRowSorter(true);
        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        verEstado.setText("Ver estado / resultado (CU-12)");
        verEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                verEstadoActionPerformed(evento);
            }
        });
        botones.add(verEstado);
        responder.setText("Responder evidencia (CU-12)");
        responder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                responderActionPerformed(evento);
            }
        });
        botones.add(responder);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton responder;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    private javax.swing.JButton verEstado;
    // End of variables declaration//GEN-END:variables
}
