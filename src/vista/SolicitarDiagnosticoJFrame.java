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
import java.util.UUID;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import modelo.cultivo.LoteFicha;
import modelo.diagnostico.RegistroSolicitudDiagnostico;

/** Vista para que el agricultor solicite un diagnóstico. */
public class SolicitarDiagnosticoJFrame extends JPanel {
    private final Connection conexion;
    private final int agricultorId;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public SolicitarDiagnosticoJFrame() {
        this(null, 0);
    }

    /** Prepara el formulario para el envío de solicitudes. */
    public SolicitarDiagnosticoJFrame(Connection conexion, int agricultorId) {
        this.conexion = conexion;
        this.agricultorId = agricultorId;
        initComponents();
    }

    /**
     * Muestra primero el panel de lote y síntomas y después el selector de
     * imágenes. Cancelar cualquiera de los pasos devuelve empty y no envía
     * una solicitud parcial.
     */
    public Optional<RegistroSolicitudDiagnostico> solicitar(
            List<LoteFicha> lotes) {
        if (lotes.isEmpty()) {
            mostrarError("No hay lotes disponibles. Registre un lote antes "
                + "de solicitar un diagnóstico.");
            return Optional.empty();
        }

        DatosSolicitudDiagnosticoJDialog formulario =
            new DatosSolicitudDiagnosticoJDialog(this);
        formulario.cargarLotes(lotes);
        formulario.setTitle("Nueva solicitud de diagnóstico");
        formulario.setVisible(true);

        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }

        JFileChooser selectorFotografias = new JFileChooser();
        selectorFotografias.setDialogTitle(
            "Seleccione de 1 a 5 fotografías");
        selectorFotografias.setAcceptAllFileFilterUsed(false);
        selectorFotografias.setFileFilter(new FileNameExtensionFilter(
            "Imágenes JPG, JPEG y PNG", "jpg", "jpeg", "png"));
        selectorFotografias.setMultiSelectionEnabled(true);
        if (selectorFotografias.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return Optional.empty();
        }
        List<Path> fotografias = Arrays.stream(
                selectorFotografias.getSelectedFiles())
            .map(archivo -> archivo.toPath())
            .toList();
        if (fotografias.isEmpty() || fotografias.size() > 5) {
            mostrarError("Seleccione entre 1 y 5 fotografías");
            return Optional.empty();
        }
        LoteFicha lote = formulario.loteSeleccionado();
        return Optional.of(new RegistroSolicitudDiagnostico(
            lote == null ? 0 : lote.id(),
            formulario.sintomasIngresados(),
            fotografias));
    }

    /**
     * Recoge lote, síntomas y fotos; valida los requisitos antes de guardar la
     * solicitud y sus archivos.
     */
    private void enviarActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_enviarActionPerformed
        try {
            List<LoteFicha> lotes = listarLotesPropios();
            if (lotes.isEmpty()) {
                mostrarError("Registre primero un lote de siembra");
                return;
            }
            Optional<RegistroSolicitudDiagnostico> solicitud =
                solicitar(lotes);
            if (solicitud.isEmpty()) {
                return;
            }
            RegistroSolicitudDiagnostico registro = solicitud.get();
            String sintomas = registro.sintomas() == null
                ? null : registro.sintomas().trim();
            if (sintomas == null || sintomas.length() < 10
                    || sintomas.length() > 500) {
                throw new IllegalArgumentException(
                    "Síntomas: longitud entre 10 y 500");
            }
            if (agricultorId <= 0) {
                throw new IllegalArgumentException("Agricultor no válido");
            }
            if (registro.loteId() <= 0) {
                throw new IllegalArgumentException("Seleccione un lote");
            }
            if (registro.fotografias().isEmpty()
                    || registro.fotografias().size() > 5) {
                throw new IllegalArgumentException(
                    "Adjunte entre 1 y 5 fotografías");
            }
            guardarSolicitud(registro, sintomas);
            mostrarMensaje("Solicitud enviada correctamente");
        } catch (SQLException | IOException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo enviar la solicitud" : error.getMessage());
        }
    }//GEN-LAST:event_enviarActionPerformed

    private List<LoteFicha> listarLotesPropios() throws SQLException {
        List<LoteFicha> lotes = new ArrayList<>();
        String consulta = "SELECT l.ID_LOTE,l.CODIGO,l.NOMBRE,l.ID_PLANTA,"
            + "p.NOMBRE_COMUN,l.FECHA_SIEMBRA,l.ESTADO "
            + "FROM LOTE_SIEMBRA l JOIN PLANTA_MEDICINAL p "
            + "ON p.ID_PLANTA=l.ID_PLANTA WHERE l.ID_AGRICULTOR=? "
            + "ORDER BY l.ID_LOTE";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, agricultorId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lotes.add(new LoteFicha(
                        resultado.getInt("ID_LOTE"),
                        resultado.getString("CODIGO"),
                        resultado.getString("NOMBRE"),
                        resultado.getInt("ID_PLANTA"),
                        resultado.getString("NOMBRE_COMUN"),
                        resultado.getString("FECHA_SIEMBRA"),
                        resultado.getString("ESTADO")));
                }
            }
        }
        return lotes;
    }

    private void guardarSolicitud(RegistroSolicitudDiagnostico solicitud,
            String sintomas) throws SQLException, IOException {
        // La solicitud y todas sus fotos se confirman o revierten como una unidad.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        List<Path> fotografiasCopiadas = new ArrayList<>();
        try {
            try (PreparedStatement verificar = conexion.prepareStatement(
                    "SELECT 1 FROM LOTE_SIEMBRA "
                    + "WHERE ID_LOTE=? AND ID_AGRICULTOR=?")) {
                verificar.setInt(1, solicitud.loteId());
                verificar.setInt(2, agricultorId);
                try (ResultSet resultado = verificar.executeQuery()) {
                    if (!resultado.next()) {
                        throw new IllegalArgumentException(
                            "El lote seleccionado no pertenece al agricultor");
                    }
                }
            }
            try (PreparedStatement verificar = conexion.prepareStatement(
                    "SELECT 1 FROM SOLICITUD_DIAGNOSTICO "
                    + "WHERE ID_LOTE=? AND ESTADO='PENDIENTE'")) {
                verificar.setInt(1, solicitud.loteId());
                try (ResultSet resultado = verificar.executeQuery()) {
                    if (resultado.next()) {
                        throw new IllegalArgumentException(
                            "Ya existe una solicitud pendiente para este lote");
                    }
                }
            }

            int siguienteCodigo;
            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT COUNT(*) + 1 FROM SOLICITUD_DIAGNOSTICO");
                 ResultSet resultado = consulta.executeQuery()) {
                resultado.next();
                siguienteCodigo = resultado.getInt(1);
            }
            String codigo = "SD-" + String.format("%03d", siguienteCodigo);
            String fecha = LocalDateTime.now().toString();
            int solicitudId;
            try (PreparedStatement insertar = conexion.prepareStatement(
                    "INSERT INTO SOLICITUD_DIAGNOSTICO(CODIGO,ID_LOTE,"
                    + "DESCRIPCION_SINTOMAS,FECHA_SOLICITUD,ESTADO) "
                    + "VALUES(?,?,?,?, 'PENDIENTE')")) {
                insertar.setString(1, codigo);
                insertar.setInt(2, solicitud.loteId());
                insertar.setString(3, sintomas);
                insertar.setString(4, fecha);
                insertar.executeUpdate();
            }
            try (PreparedStatement consulta =
                    conexion.prepareStatement("SELECT last_insert_rowid()");
                 ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    throw new SQLException(
                        "No se pudo obtener el ID de la solicitud");
                }
                solicitudId = resultado.getInt(1);
            }

            for (Path fotografia : solicitud.fotografias()) {
                Path copiada = copiarFotografia(
                    fotografia, "diagnosticos/SD-" + solicitudId);
                fotografiasCopiadas.add(copiada);
                guardarMetadatosFotografia(copiada, fecha, solicitudId);
            }
            List<Integer> agronomos = listarAgronomos();
            for (int agronomoId : agronomos) {
                try (PreparedStatement insertar = conexion.prepareStatement(
                        "INSERT INTO NOTIFICACION(ID_USUARIO_DESTINO,"
                        + "ID_SOLICITUD,TIPO,MENSAJE,FECHA_CREACION) "
                        + "VALUES(?,?,?,?,?)")) {
                    insertar.setInt(1, agronomoId);
                    insertar.setInt(2, solicitudId);
                    insertar.setString(3, "NUEVA_SOLICITUD");
                    insertar.setString(4, "Nueva solicitud " + codigo);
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
            int solicitudId) throws SQLException, IOException {
        Path raizImagenes = Paths.get(System.getProperty("user.dir"))
            .toAbsolutePath().normalize().resolve("imagenes");
        String nombre = archivo.getFileName().toString();
        String extension = nombre.substring(nombre.lastIndexOf('.') + 1)
            .toUpperCase(Locale.ROOT);
        String rutaRelativa = raizImagenes.relativize(archivo).toString()
            .replace('\\', '/');
        try (PreparedStatement insertar = conexion.prepareStatement(
                "INSERT INTO FOTOGRAFIA(NOMBRE_ARCHIVO,RUTA_RELATIVA,FORMATO,"
                + "TAMANO_BYTES,FECHA_REGISTRO,ID_SOLICITUD) "
                + "VALUES(?,?,?,?,?,?)")) {
            insertar.setString(1, nombre);
            insertar.setString(2, rutaRelativa);
            insertar.setString(3, extension);
            insertar.setLong(4, Files.size(archivo));
            insertar.setString(5, fecha);
            insertar.setInt(6, solicitudId);
            insertar.executeUpdate();
        }
    }

    /** Informa que la solicitud se completó correctamente. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Muestra errores del flujo de solicitud en su contexto. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Solicitar diagnóstico");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollInstrucciones = new javax.swing.JScrollPane();
        instrucciones = new javax.swing.JTextArea();
        botones = new javax.swing.JPanel();
        enviar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        instrucciones.setEditable(false);
        instrucciones.setLineWrap(true);
        instrucciones.setWrapStyleWord(true);
        instrucciones.setText(
            "Seleccione uno de sus lotes, describa los síntomas y adjunte "
            + "entre 1 y 5 fotografías JPG, JPEG o PNG (máximo 5 MB cada una).");
        scrollInstrucciones.setViewportView(instrucciones);
        add(scrollInstrucciones, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        enviar.setText("Enviar solicitud (CU-09)");
        enviar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                enviarActionPerformed(evento);
            }
        });
        botones.add(enviar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton enviar;
    private javax.swing.JTextArea instrucciones;
    private javax.swing.JScrollPane scrollInstrucciones;
    // End of variables declaration//GEN-END:variables
}
