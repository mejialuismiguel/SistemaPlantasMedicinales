package vista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteFicha;

/** Vista para consultar y registrar lotes de siembra. */
public class LotesJFrame extends JPanel {
    private final Connection conexion;
    private final int agricultorId;
    private final DefaultTableModel modelo;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public LotesJFrame() {
        this(null, 0);
    }

    /** Prepara la vista y carga los lotes cuando existe una conexión. */
    public LotesJFrame(Connection conexion, int agricultorId) {
        this.conexion = conexion;
        this.agricultorId = agricultorId;
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        if (conexion != null) {
            try {
                cargarLotes();
            } catch (SQLException error) {
                mostrarError("No se pudieron cargar los lotes: "
                    + error.getMessage());
            }
        }
    }

    /** Consulta y muestra solo los lotes del agricultor autenticado. */
    private void cargarLotes() throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String consulta = "SELECT l.ID_LOTE,l.CODIGO,l.NOMBRE,l.ID_PLANTA,"
            + "p.NOMBRE_COMUN,l.FECHA_SIEMBRA,l.ESTADO "
            + "FROM LOTE_SIEMBRA l JOIN PLANTA_MEDICINAL p "
            + "ON p.ID_PLANTA=l.ID_PLANTA WHERE l.ID_AGRICULTOR=? "
            + "ORDER BY l.ID_LOTE";
        try (PreparedStatement sentencia =
                conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, agricultorId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    filas.add(new Object[]{
                        resultado.getInt("ID_LOTE"),
                        resultado.getString("CODIGO"),
                        resultado.getString("NOMBRE"),
                        resultado.getString("NOMBRE_COMUN"),
                        resultado.getString("FECHA_SIEMBRA"),
                        resultado.getString("ESTADO")
                    });
                }
            }
        }
        modelo.setRowCount(0);
        for (Object[] fila : filas) {
            modelo.addRow(fila);
        }
    }

    /** Valida los datos y registra el lote dentro de una transacción. */
    private void registrarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_registrarActionPerformed
        try {
            List<PlantaOpcion> plantas = listarPlantas();
            if (plantas.isEmpty()) {
                mostrarError("Registre primero al menos una planta");
                return;
            }
            Optional<LoteFicha> loteSolicitado = solicitarRegistro(plantas);
            if (loteSolicitado.isEmpty()) {
                return;
            }

            LoteFicha lote = loteSolicitado.get();
            String nombre = lote.nombre() == null ? null : lote.nombre().trim();
            if (nombre == null || nombre.length() < 3 || nombre.length() > 50) {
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
                if (lote.fechaSiembra() == null) {
                    throw new IllegalArgumentException("Complete todos los campos");
                }
                fechaSiembra = LocalDate.parse(lote.fechaSiembra().trim());
            } catch (DateTimeParseException error) {
                throw new IllegalArgumentException(
                    "Fecha de siembra inválida: use el formato YYYY-MM-DD");
            }
            if (fechaSiembra.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                    "La fecha de siembra no puede ser futura");
            }
            if (nombreOcupado(nombre)) {
                throw new IllegalArgumentException(
                    "Ya existe un lote con ese nombre para este agricultor");
            }
            guardarLote(lote, nombre, fechaSiembra);
            cargarLotes();
            mostrarMensaje("Lote registrado correctamente");
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo registrar el lote" : error.getMessage());
        }
    }//GEN-LAST:event_registrarActionPerformed

    private List<PlantaOpcion> listarPlantas() throws SQLException {
        List<PlantaOpcion> plantas = new ArrayList<>();
        String consulta = "SELECT ID_PLANTA,NOMBRE_COMUN "
            + "FROM PLANTA_MEDICINAL ORDER BY NOMBRE_COMUN,ID_PLANTA";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                plantas.add(new PlantaOpcion(
                    resultado.getInt("ID_PLANTA"),
                    resultado.getString("NOMBRE_COMUN")));
            }
        }
        return plantas;
    }

    private boolean nombreOcupado(String nombre) throws SQLException {
        String consulta = "SELECT 1 FROM LOTE_SIEMBRA "
            + "WHERE ID_AGRICULTOR=? AND NOMBRE=?";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, agricultorId);
            sentencia.setString(2, nombre);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private void guardarLote(LoteFicha lote, String nombre,
            LocalDate fechaSiembra) throws SQLException {
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            try (PreparedStatement verificar = conexion.prepareStatement(
                    "SELECT 1 FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?")) {
                verificar.setInt(1, lote.plantaId());
                try (ResultSet resultado = verificar.executeQuery()) {
                    if (!resultado.next()) {
                        throw new IllegalArgumentException(
                            "La planta seleccionada ya no existe");
                    }
                }
            }
            int siguienteCodigo;
            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT COUNT(*) + 1 FROM LOTE_SIEMBRA");
                 ResultSet resultado = consulta.executeQuery()) {
                resultado.next();
                siguienteCodigo = resultado.getInt(1);
            }
            String codigo = "LS-" + String.format("%03d", siguienteCodigo);
            try (PreparedStatement insertar = conexion.prepareStatement(
                    "INSERT INTO LOTE_SIEMBRA(CODIGO,NOMBRE,ID_AGRICULTOR,"
                    + "ID_PLANTA,FECHA_SIEMBRA) VALUES(?,?,?,?,?)")) {
                insertar.setString(1, codigo);
                insertar.setString(2, nombre);
                insertar.setInt(3, agricultorId);
                insertar.setInt(4, lote.plantaId());
                insertar.setString(5, fechaSiembra.toString());
                insertar.executeUpdate();
            }
            conexion.commit();
        } catch (SQLException | RuntimeException error) {
            conexion.rollback();
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    /**
     * Abre el diálogo de captura, carga las plantas y transforma
     * los datos aceptados en una ficha. Si se cancela, devuelve empty.
     */
    public Optional<LoteFicha> solicitarRegistro(List<PlantaOpcion> plantas) {
        RegistrarLoteJDialog formulario = new RegistrarLoteJDialog(this);
        formulario.cargarPlantas(plantas);
        formulario.setTitle("Registrar lote");
        formulario.setVisible(true);

        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }

        PlantaOpcion planta = formulario.plantaSeleccionada();
        if (planta == null) {
            return Optional.of(new LoteFicha(
                0, null, formulario.nombreIngresado(), 0, null,
                formulario.fechaIngresada(), null));
        }
        return Optional.of(new LoteFicha(
            0, null, formulario.nombreIngresado(), planta.id(),
            planta.nombreComun(), formulario.fechaIngresada(), "ACTIVO"));
    }

    /** Muestra el resultado de una operación de lotes. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Informa errores en el contexto de los lotes de siembra. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Lotes de siembra");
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

        titulo.setText("Mis lotes de siembra");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Código", "Lote", "Planta", "Siembra", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tabla.setAutoCreateRowSorter(true);
        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        registrar.setText("Registrar lote (CU-05)");
        registrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                registrarActionPerformed(evento);
            }
        });
        botones.add(registrar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
