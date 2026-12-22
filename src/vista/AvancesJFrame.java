package vista;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.cultivo.EtapaOpcion;
import modelo.cultivo.LoteFicha;
import modelo.cultivo.RegistroAvance;

/** Formulario para consultar y registrar avances de crecimiento. */
public class AvancesJFrame extends JPanel {
    private final Connection conexion;
    private final int agricultorId;
    private final DefaultTableModel modelo;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public AvancesJFrame() {
        this(null, 0);
    }

    /** Prepara la tabla y carga los avances cuando existe una conexión. */
    public AvancesJFrame(Connection conexion, int agricultorId) {
        this.conexion = conexion;
        this.agricultorId = agricultorId;
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        if (conexion != null) {
            try {
                cargarAvances();
            } catch (SQLException error) {
                mostrarError("No se pudieron cargar los avances: "
                    + error.getMessage());
            }
        }
    }

    private void cargarAvances() throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String consulta = "SELECT a.ID_AVANCE,l.NOMBRE AS NOMBRE_LOTE,"
            + "a.FECHA_OBSERVACION,a.ALTURA_PROMEDIO,"
            + "e.NOMBRE AS NOMBRE_ETAPA FROM AVANCE_CRECIMIENTO a "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=a.ID_LOTE "
            + "JOIN ETAPA_FENOLOGICA e ON e.ID_ETAPA=a.ID_ETAPA "
            + "WHERE l.ID_AGRICULTOR=? ORDER BY a.FECHA_OBSERVACION DESC";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, agricultorId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    filas.add(new Object[]{
                        resultado.getInt("ID_AVANCE"),
                        resultado.getString("NOMBRE_LOTE"),
                        resultado.getString("FECHA_OBSERVACION"),
                        resultado.getDouble("ALTURA_PROMEDIO"),
                        resultado.getString("NOMBRE_ETAPA")
                    });
                }
            }
        }
        modelo.setRowCount(0);
        for (Object[] fila : filas) {
            modelo.addRow(fila);
        }
    }

    /**
     * Prepara las opciones, recoge los datos del diálogo, los valida, los guarda
     * y actualiza la tabla para mostrar el avance recién creado.
     */
    private void registrarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_registrarActionPerformed
        try {
            List<LoteFicha> lotes = listarLotesPropios();
            if (lotes.isEmpty()) {
                mostrarError("Registre primero un lote de siembra");
                return;
            }
            List<EtapaOpcion> etapas = listarEtapasActivas();
            if (etapas.isEmpty()) {
                mostrarError("No hay etapas fenológicas activas");
                return;
            }
            Optional<RegistroAvance> solicitado =
                solicitarRegistro(lotes, etapas);
            if (solicitado.isEmpty()) {
                return;
            }
            RegistroAvance registro = solicitado.get();
            validarDatos(registro);
            guardarAvance(registro);
            cargarAvances();
            mostrarMensaje("Avance registrado correctamente");
        } catch (SQLException | IOException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo registrar el avance" : error.getMessage());
        }
    }//GEN-LAST:event_registrarActionPerformed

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

    private List<EtapaOpcion> listarEtapasActivas() throws SQLException {
        List<EtapaOpcion> etapas = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT ID_ETAPA,NOMBRE,ORDEN FROM ETAPA_FENOLOGICA "
                + "WHERE ACTIVO=1 ORDER BY ORDEN");
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                etapas.add(new EtapaOpcion(
                    resultado.getInt("ID_ETAPA"),
                    resultado.getString("NOMBRE"),
                    resultado.getInt("ORDEN")));
            }
        }
        return etapas;
    }

    private void validarDatos(RegistroAvance registro) {
        if (registro.loteId() <= 0) {
            throw new IllegalArgumentException("Seleccione un lote");
        }
        if (registro.etapaId() <= 0) {
            throw new IllegalArgumentException("Seleccione una etapa");
        }
        if (agricultorId <= 0) {
            throw new IllegalArgumentException("Agricultor no válido");
        }

        LocalDate fechaObservacion;
        try {
            if (registro.fechaObservacion() == null) {
                throw new IllegalArgumentException("Complete la fecha");
            }
            fechaObservacion = LocalDate.parse(registro.fechaObservacion().trim());
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException(
                "Fecha de observación inválida: use el formato YYYY-MM-DD");
        }

        double altura;
        try {
            if (registro.alturaPromedio() == null) {
                throw new NumberFormatException();
            }
            altura = Double.parseDouble(registro.alturaPromedio().trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(
                "Altura promedio: ingrese un número válido");
        }
        if (!Double.isFinite(altura) || altura < 0.1 || altura > 500) {
            throw new IllegalArgumentException(
                "Altura promedio debe estar entre 0.1 y 500 cm");
        }
    }

    private void guardarAvance(RegistroAvance registro)
            throws SQLException, IOException {
        // El avance, su foto y la etapa del lote deben guardarse como una unidad.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        Path fotografiaCopiada = null;
        try {
            String fechaSiembraTexto;
            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT FECHA_SIEMBRA FROM LOTE_SIEMBRA "
                    + "WHERE ID_LOTE=? AND ID_AGRICULTOR=?")) {
                consulta.setInt(1, registro.loteId());
                consulta.setInt(2, agricultorId);
                try (ResultSet resultado = consulta.executeQuery()) {
                    fechaSiembraTexto = resultado.next()
                        ? resultado.getString(1) : null;
                }
            }
            if (fechaSiembraTexto == null) {
                throw new IllegalArgumentException(
                    "El lote seleccionado no pertenece al agricultor");
            }
            LocalDate fechaSiembra = LocalDate.parse(fechaSiembraTexto);
            LocalDate fechaObservacion =
                LocalDate.parse(registro.fechaObservacion().trim());
            if (fechaObservacion.isBefore(fechaSiembra)
                    || fechaObservacion.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                    "La fecha debe estar entre la siembra y hoy");
            }
            try (PreparedStatement verificar = conexion.prepareStatement(
                    "SELECT 1 FROM ETAPA_FENOLOGICA "
                    + "WHERE ID_ETAPA=? AND ACTIVO=1")) {
                verificar.setInt(1, registro.etapaId());
                try (ResultSet resultado = verificar.executeQuery()) {
                    if (!resultado.next()) {
                        throw new IllegalArgumentException(
                            "La etapa fenológica seleccionada no está activa");
                    }
                }
            }

            int avanceId;
            try (PreparedStatement insertar = conexion.prepareStatement(
                    "INSERT INTO AVANCE_CRECIMIENTO(ID_LOTE,FECHA_OBSERVACION,"
                    + "ALTURA_PROMEDIO,ID_ETAPA,FECHA_REGISTRO) "
                    + "VALUES(?,?,?,?,?)")) {
                insertar.setInt(1, registro.loteId());
                insertar.setString(2, fechaObservacion.toString());
                insertar.setDouble(3,
                    Double.parseDouble(registro.alturaPromedio().trim()));
                insertar.setInt(4, registro.etapaId());
                insertar.setString(5, LocalDateTime.now().toString());
                insertar.executeUpdate();
            }
            try (PreparedStatement consulta =
                    conexion.prepareStatement("SELECT last_insert_rowid()");
                 ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    throw new SQLException("No se pudo obtener el ID del avance");
                }
                avanceId = resultado.getInt(1);
            }
            if (registro.fotografia() != null) {
                fotografiaCopiada = copiarFotografia(
                    registro.fotografia(), registro.loteId());
                guardarMetadatosFotografia(fotografiaCopiada, avanceId);
            }
            actualizarEtapaLote(registro.loteId());
            conexion.commit();
        } catch (SQLException | IOException | RuntimeException error) {
            try {
                conexion.rollback();
            } catch (SQLException errorReversion) {
                error.addSuppressed(errorReversion);
            }
            if (fotografiaCopiada != null) {
                try {
                    Files.deleteIfExists(fotografiaCopiada);
                } catch (IOException errorBorrado) {
                    error.addSuppressed(errorBorrado);
                }
            }
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private Path copiarFotografia(Path origen, int loteId) throws IOException {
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
        Path directorio = raizImagenes.resolve(
            "cultivos/LS-" + loteId).normalize();
        if (!directorio.startsWith(raizImagenes)) {
            throw new IllegalArgumentException("Ruta inválida");
        }
        Files.createDirectories(directorio);
        return Files.copy(origen,
            directorio.resolve(UUID.randomUUID() + "." + extension));
    }

    private void guardarMetadatosFotografia(Path archivo, int avanceId)
            throws SQLException, IOException {
        Path raizImagenes = Paths.get(System.getProperty("user.dir"))
            .toAbsolutePath().normalize().resolve("imagenes");
        String nombre = archivo.getFileName().toString();
        String extension = nombre.substring(nombre.lastIndexOf('.') + 1)
            .toUpperCase(Locale.ROOT);
        String rutaRelativa = raizImagenes.relativize(archivo).toString()
            .replace('\\', '/');
        try (PreparedStatement insertar = conexion.prepareStatement(
                "INSERT INTO FOTOGRAFIA(NOMBRE_ARCHIVO,RUTA_RELATIVA,FORMATO,"
                + "TAMANO_BYTES,FECHA_REGISTRO,ID_AVANCE) VALUES(?,?,?,?,?,?)")) {
            insertar.setString(1, nombre);
            insertar.setString(2, rutaRelativa);
            insertar.setString(3, extension);
            insertar.setLong(4, Files.size(archivo));
            insertar.setString(5, LocalDateTime.now().toString());
            insertar.setInt(6, avanceId);
            insertar.executeUpdate();
        }
    }

    private void actualizarEtapaLote(int loteId) throws SQLException {
        Integer etapa;
        try (PreparedStatement consulta = conexion.prepareStatement(
                "SELECT ID_ETAPA FROM AVANCE_CRECIMIENTO WHERE ID_LOTE=? "
                + "ORDER BY FECHA_OBSERVACION DESC,FECHA_REGISTRO DESC,"
                + "ID_AVANCE DESC LIMIT 1")) {
            consulta.setInt(1, loteId);
            try (ResultSet resultado = consulta.executeQuery()) {
                etapa = resultado.next() ? resultado.getInt(1) : null;
            }
        }
        if (etapa != null) {
            try (PreparedStatement actualizar = conexion.prepareStatement(
                    "UPDATE LOTE_SIEMBRA SET ID_ETAPA_ACTUAL=? WHERE ID_LOTE=?")) {
                actualizar.setInt(1, etapa);
                actualizar.setInt(2, loteId);
                actualizar.executeUpdate();
            }
        }
    }

    /**
     * Primero captura lote, fecha, altura y etapa; después ofrece adjuntar
     * una fotografía. Si se cancela el selector, todavía se puede confirmar
     * que el avance se guarde sin imagen.
     */
    public Optional<RegistroAvance> solicitarRegistro(List<LoteFicha> lotes,
            List<EtapaOpcion> etapas) {
        RegistrarAvanceJDialog formulario = new RegistrarAvanceJDialog(this);
        formulario.cargarOpciones(lotes, etapas);
        formulario.setTitle("Registrar avance");
        formulario.setVisible(true);

        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }

        Path fotografia = elegirFotografia();
        if (fotografia == null) {
            ConfirmacionJDialog confirmacion = new ConfirmacionJDialog(this);
            confirmacion.setTitle("Sin fotografía");
            confirmacion.setPregunta("¿Guardar el avance sin fotografía?");
            confirmacion.setVisible(true);
            if (!confirmacion.fueConfirmado()) {
                return Optional.empty();
            }
        }

        LoteFicha lote = formulario.loteSeleccionado();
        EtapaOpcion etapa = formulario.etapaSeleccionada();
        if (lote == null || etapa == null) {
            return Optional.of(new RegistroAvance(
                    0, formulario.fechaIngresada(), formulario.alturaIngresada(),
                    0, fotografia));
        }
        return Optional.of(new RegistroAvance(
                lote.id(), formulario.fechaIngresada(), formulario.alturaIngresada(),
                etapa.id(), fotografia));
    }

    /** Muestra una confirmación después de una operación correcta. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Presenta errores de registro con el contexto de esta pantalla. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Avances de crecimiento");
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
        registrar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        titulo.setText("Avances de crecimiento");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Lote", "Fecha", "Altura cm", "Etapa"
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
        registrar.setText("Registrar avance (CU-06)");
        registrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                registrarActionPerformed(evento);
            }
        });
        botones.add(registrar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    /** Abre el selector de archivos para adjuntar una foto opcional al avance. */
    private Path elegirFotografia() {
        JFileChooser selector = new JFileChooser();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return selector.getSelectedFile().toPath();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
