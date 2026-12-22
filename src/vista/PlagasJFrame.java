package vista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.AfeccionFicha;
import modelo.catalogo.PlantaOpcion;

/** Vista del catálogo de plagas y enfermedades. */
public class PlagasJFrame extends JPanel {
    private final Connection conexion;
    private final DefaultTableModel modelo;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public PlagasJFrame() {
        this(null);
    }

    /** Prepara el formulario y carga el catálogo cuando hay conexión. */
    public PlagasJFrame(Connection conexion) {
        this.conexion = conexion;
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        if (conexion != null) {
            try {
                cargarAfecciones();
            } catch (SQLException error) {
                mostrarError("No se pudo cargar el catálogo: "
                    + error.getMessage());
            }
        }
    }

    /** Reemplaza la lista visible con las afecciones del catálogo. */
    public void mostrarAfecciones(List<AfeccionFicha> afecciones) {
        modelo.setRowCount(0);
        for (AfeccionFicha afeccion : afecciones) {
            modelo.addRow(new Object[]{
                afeccion.id(), afeccion.codigo(), afeccion.nombre(), afeccion.tipo()
            });
        }
    }

    private void cargarAfecciones() throws SQLException {
        List<AfeccionFicha> afecciones = new ArrayList<>();
        String consulta = "SELECT ID_AFECCION,CODIGO,NOMBRE,TIPO,SINTOMAS,"
            + "TRATAMIENTO_SUGERIDO FROM PLAGA_ENFERMEDAD "
            + "ORDER BY ID_AFECCION";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                afecciones.add(new AfeccionFicha(
                    resultado.getInt("ID_AFECCION"),
                    resultado.getString("CODIGO"),
                    resultado.getString("NOMBRE"),
                    resultado.getString("TIPO"),
                    resultado.getString("SINTOMAS"),
                    resultado.getString("TRATAMIENTO_SUGERIDO"),
                    List.of()));
            }
        }
        mostrarAfecciones(afecciones);
    }

    /** Carga plantas para asociar, valida la afección y la registra. */
    private void registrarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_registrarActionPerformed
        try {
            List<PlantaOpcion> plantas = listarPlantas();
            if (plantas.isEmpty()) {
                mostrarError("Registre primero al menos una planta");
                return;
            }
            Optional<AfeccionFicha> solicitada = solicitarRegistro(plantas);
            if (solicitada.isEmpty()) {
                return;
            }
            AfeccionFicha ficha = normalizarYValidar(solicitada.get());
            guardarAfeccion(ficha);
            cargarAfecciones();
            mostrarMensaje("Afección registrada correctamente");
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo registrar la afección" : error.getMessage());
        }
    }//GEN-LAST:event_registrarActionPerformed

    /** Busca por nombre y abre la tabla de resultados, o no hace nada si se cancela. */
    private void consultarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_consultarActionPerformed
        Optional<String> filtro = solicitarFiltro();
        if (filtro.isEmpty()) {
            return;
        }
        List<AfeccionFicha> coincidencias = new ArrayList<>();
        String consulta = "SELECT ID_AFECCION,CODIGO,NOMBRE,TIPO,SINTOMAS,"
            + "TRATAMIENTO_SUGERIDO FROM PLAGA_ENFERMEDAD "
            + "WHERE NOMBRE LIKE ? COLLATE NOCASE ORDER BY NOMBRE";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, "%" + filtro.get().trim() + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    coincidencias.add(new AfeccionFicha(
                        resultado.getInt("ID_AFECCION"),
                        resultado.getString("CODIGO"),
                        resultado.getString("NOMBRE"),
                        resultado.getString("TIPO"),
                        resultado.getString("SINTOMAS"),
                        resultado.getString("TRATAMIENTO_SUGERIDO"),
                        List.of()));
                }
            }
            mostrarResultados(coincidencias);
        } catch (SQLException error) {
            mostrarError("No se pudo consultar el catálogo: "
                + error.getMessage());
        }
    }//GEN-LAST:event_consultarActionPerformed

    private List<PlantaOpcion> listarPlantas() throws SQLException {
        List<PlantaOpcion> plantas = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT ID_PLANTA,NOMBRE_COMUN FROM PLANTA_MEDICINAL "
                + "ORDER BY NOMBRE_COMUN,ID_PLANTA");
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                plantas.add(new PlantaOpcion(
                    resultado.getInt("ID_PLANTA"),
                    resultado.getString("NOMBRE_COMUN")));
            }
        }
        return plantas;
    }

    private AfeccionFicha normalizarYValidar(AfeccionFicha ficha) {
        String nombre = limpiar(ficha.nombre());
        String tipo = limpiar(ficha.tipo()).toUpperCase(Locale.ROOT);
        String sintomas = limpiar(ficha.sintomas());
        String tratamiento = limpiar(ficha.tratamiento());
        validarLongitud(nombre, 3, 60, "Nombre");
        validarLongitud(sintomas, 10, 500, "Síntomas");
        validarLongitud(tratamiento, 10, 500, "Tratamiento");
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

    private void guardarAfeccion(AfeccionFicha ficha) throws SQLException {
        // Se guarda la afección y sus asociaciones a plantas en una sola transacción.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            for (int plantaId : ficha.plantas()) {
                if (!existe("SELECT 1 FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?",
                        plantaId)) {
                    throw new IllegalArgumentException(
                        "La planta seleccionada ya no existe: " + plantaId);
                }
                String duplicada = "SELECT 1 FROM PLANTA_AFECCION pa "
                    + "JOIN PLAGA_ENFERMEDAD a ON a.ID_AFECCION=pa.ID_AFECCION "
                    + "WHERE pa.ID_PLANTA=? AND a.NOMBRE=? COLLATE NOCASE";
                try (PreparedStatement sentencia =
                        conexion.prepareStatement(duplicada)) {
                    sentencia.setInt(1, plantaId);
                    sentencia.setString(2, ficha.nombre());
                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (resultado.next()) {
                            throw new IllegalArgumentException(
                                "La afección ya está asociada con la planta "
                                + plantaId);
                        }
                    }
                }
            }

            Integer afeccionId = buscarAfeccion(ficha.nombre(), ficha.tipo());
            if (afeccionId == null) {
                int siguienteCodigo;
                try (PreparedStatement consulta = conexion.prepareStatement(
                        "SELECT COUNT(*) + 1 FROM PLAGA_ENFERMEDAD");
                     ResultSet resultado = consulta.executeQuery()) {
                    resultado.next();
                    siguienteCodigo = resultado.getInt(1);
                }
                String codigo = "PE-" + String.format("%03d", siguienteCodigo);
                try (PreparedStatement insertar = conexion.prepareStatement(
                        "INSERT INTO PLAGA_ENFERMEDAD(CODIGO,NOMBRE,TIPO,"
                        + "SINTOMAS,TRATAMIENTO_SUGERIDO) VALUES(?,?,?,?,?)")) {
                    insertar.setString(1, codigo);
                    insertar.setString(2, ficha.nombre());
                    insertar.setString(3, ficha.tipo());
                    insertar.setString(4, ficha.sintomas());
                    insertar.setString(5, ficha.tratamiento());
                    insertar.executeUpdate();
                }
                try (PreparedStatement consulta = conexion.prepareStatement(
                        "SELECT last_insert_rowid()");
                     ResultSet resultado = consulta.executeQuery()) {
                    if (!resultado.next()) {
                        throw new SQLException(
                            "No se pudo obtener el ID de la afección");
                    }
                    afeccionId = resultado.getInt(1);
                }
            }
            try (PreparedStatement asociar = conexion.prepareStatement(
                    "INSERT INTO PLANTA_AFECCION(ID_PLANTA,ID_AFECCION) "
                    + "VALUES(?,?)")) {
                for (int plantaId : ficha.plantas()) {
                    asociar.setInt(1, plantaId);
                    asociar.setInt(2, afeccionId);
                    asociar.addBatch();
                }
                asociar.executeBatch();
            }
            conexion.commit();
        } catch (SQLException | RuntimeException error) {
            try {
                conexion.rollback();
            } catch (SQLException errorReversion) {
                error.addSuppressed(errorReversion);
            }
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private Integer buscarAfeccion(String nombre, String tipo)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT ID_AFECCION FROM PLAGA_ENFERMEDAD "
                + "WHERE NOMBRE=? COLLATE NOCASE AND TIPO=?")) {
            sentencia.setString(1, nombre);
            sentencia.setString(2, tipo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? resultado.getInt(1) : null;
            }
        }
    }

    private boolean existe(String consulta, int id) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private String limpiar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Complete todos los campos");
        }
        return valor.trim();
    }

    private void validarLongitud(String valor, int minimo, int maximo,
            String campo) {
        if (valor.length() < minimo || valor.length() > maximo) {
            throw new IllegalArgumentException(
                campo + ": longitud entre " + minimo + " y " + maximo);
        }
    }

    /**
     * Carga las plantas asociables en el diálogo y devuelve una ficha
     * solo cuando el usuario confirma; el formulario principal guarda la ficha.
     */
    public Optional<AfeccionFicha> solicitarRegistro(List<PlantaOpcion> plantas) {
        RegistrarAfeccionJDialog formulario =
            new RegistrarAfeccionJDialog(this);
        formulario.cargarPlantas(plantas);
        formulario.setTitle("Registrar plaga o enfermedad");
        formulario.setVisible(true);

        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }

        return Optional.of(formulario.crearFicha());
    }

    /** Solicita el texto con el que se buscarán afecciones. */
    public Optional<String> solicitarFiltro() {
        FiltroAfeccionesJDialog formulario = new FiltroAfeccionesJDialog(this);
        formulario.setTitle("Consultar catálogo");
        formulario.setVisible(true);
        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }
        return Optional.of(formulario.filtroIngresado().trim());
    }

    /** Presenta en una tabla las coincidencias de la búsqueda. */
    public void mostrarResultados(List<AfeccionFicha> afecciones) {
        if (afecciones.isEmpty()) {
            MensajeJDialog dialogo = new MensajeJDialog(this);
            dialogo.setTitle("Resultados del catálogo");
            dialogo.setMensaje("Sin resultados");
            dialogo.setVisible(true);
            return;
        }
        ResultadosAfeccionesJDialog resultados =
            new ResultadosAfeccionesJDialog(this);
        resultados.cargarResultados(afecciones);
        resultados.setTitle("Resultados del catálogo");
        resultados.setVisible(true);
    }

    /** Confirma una operación terminada correctamente. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Muestra un error dentro del contexto del catálogo de afecciones. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Catálogo de afecciones");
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
        consultar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        titulo.setText("Catálogo de plagas y enfermedades");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Código", "Nombre", "Tipo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tabla.setAutoCreateRowSorter(true);
        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        registrar.setText("Registrar plaga/enfermedad (CU-03)");
        registrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                registrarActionPerformed(evento);
            }
        });
        botones.add(registrar);
        consultar.setText("Consultar catálogo (CU-04)");
        consultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                consultarActionPerformed(evento);
            }
        });
        botones.add(consultar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton consultar;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
