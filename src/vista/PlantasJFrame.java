package vista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.PlantaFicha;

/** Formulario para consultar, registrar y modificar fichas de plantas. */
public class PlantasJFrame extends JPanel {
    private static final List<String> PARTES_VALIDAS =
        List.of("HOJA", "FLOR", "RAIZ", "TALLO", "FRUTO", "SEMILLA");

    private final Connection conexion;
    private final int usuarioId;
    private final DefaultTableModel modelo;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public PlantasJFrame() {
        this(null, 0);
    }

    /** Prepara el catálogo y lo carga cuando existe una conexión. */
    public PlantasJFrame(Connection conexion, int usuarioId) {
        this.conexion = conexion;
        this.usuarioId = usuarioId;
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        if (conexion != null) {
            try {
                cargarPlantas();
            } catch (SQLException error) {
                mostrarError("No se pudo cargar el catálogo: "
                    + error.getMessage());
            }
        }
    }

    /** Devuelve el ID seleccionado aunque el usuario haya ordenado la tabla. */
    public Integer idSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return ((Number) modelo.getValueAt(filaModelo, 0)).intValue();
    }

    /** Actualiza las filas del catálogo sin permitir editarlas directamente. */
    public void mostrarPlantas(List<PlantaFicha> plantas) {
        modelo.setRowCount(0);
        for (PlantaFicha planta : plantas) {
            modelo.addRow(new Object[]{
                planta.id(), planta.codigo(), planta.nombreComun(),
                planta.nombreCientifico()
            });
        }
    }

    private void cargarPlantas() throws SQLException {
        List<PlantaFicha> plantas = new ArrayList<>();
        String consulta = "SELECT p.ID_PLANTA,p.CODIGO,p.NOMBRE_COMUN,"
            + "p.NOMBRE_CIENTIFICO,p.PROPIEDADES_MEDICINALES,p.RIEGO,"
            + "p.LUZ_SOLAR,p.TIPO_SUELO,p.EPOCA_COSECHA,p.HORARIO_COSECHA,"
            + "p.TECNICA_CORTE,COALESCE((SELECT group_concat(pp.PARTE, ',') "
            + "FROM PLANTA_PARTE pp WHERE pp.ID_PLANTA=p.ID_PLANTA),'') AS PARTES "
            + "FROM PLANTA_MEDICINAL p ORDER BY p.ID_PLANTA";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                String partesTexto = resultado.getString("PARTES");
                List<String> partes = partesTexto == null
                        || partesTexto.isEmpty()
                    ? List.of() : Arrays.asList(partesTexto.split(","));
                plantas.add(new PlantaFicha(
                    resultado.getInt("ID_PLANTA"),
                    resultado.getString("CODIGO"),
                    resultado.getString("NOMBRE_COMUN"),
                    resultado.getString("NOMBRE_CIENTIFICO"),
                    resultado.getString("PROPIEDADES_MEDICINALES"),
                    resultado.getString("RIEGO"),
                    resultado.getString("LUZ_SOLAR"),
                    resultado.getString("TIPO_SUELO"),
                    resultado.getString("EPOCA_COSECHA"),
                    resultado.getString("HORARIO_COSECHA"),
                    resultado.getString("TECNICA_CORTE"),
                    partes));
            }
        }
        mostrarPlantas(plantas);
    }

    /**
     * Captura y valida una ficha. Si el nombre científico ya existe, ofrece
     * modificar esa planta en lugar de insertar un duplicado.
     */
    private void registrarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_registrarActionPerformed
        Optional<PlantaFicha> solicitada = solicitarFicha(null);
        if (solicitada.isEmpty()) {
            return;
        }
        try {
            PlantaFicha ficha = normalizarYValidar(solicitada.get());
            Integer existente = buscarIdPorNombreCientifico(
                ficha.nombreCientifico(), ficha.id());
            if (existente != null) {
                if (confirmarEdicionDuplicada()) {
                    modificarPlanta(existente);
                } else {
                    mostrarError("Nombre científico duplicado");
                }
                return;
            }
            insertarPlanta(ficha);
            cargarPlantas();
            mostrarMensaje("Ficha de planta registrada correctamente");
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo registrar la ficha de planta"
                : error.getMessage());
        }
    }//GEN-LAST:event_registrarActionPerformed

    /** Obtiene la fila seleccionada y abre el flujo de modificación. */
    private void modificarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_modificarActionPerformed
        Integer id = idSeleccionado();
        if (id == null) {
            mostrarError("Seleccione una planta");
            return;
        }
        modificarPlanta(id);
    }//GEN-LAST:event_modificarActionPerformed

    private void modificarPlanta(int id) {
        try {
            PlantaFicha actual = buscarPorId(id);
            if (actual == null) {
                mostrarError("La planta seleccionada ya no existe");
                cargarPlantas();
                return;
            }
            Optional<PlantaFicha> solicitada = solicitarFicha(actual);
            if (solicitada.isEmpty()) {
                return;
            }
            PlantaFicha ficha = normalizarYValidar(solicitada.get());
            Integer duplicada = buscarIdPorNombreCientifico(
                ficha.nombreCientifico(), ficha.id());
            if (duplicada != null) {
                mostrarError("Nombre científico duplicado");
                return;
            }
            if (sinCambios(actual, ficha)) {
                mostrarMensaje("No hay cambios para guardar");
                return;
            }
            actualizarPlanta(ficha);
            cargarPlantas();
            mostrarMensaje("Ficha de planta modificada correctamente");
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo modificar la ficha de planta"
                : error.getMessage());
        }
    }

    private PlantaFicha buscarPorId(int id) throws SQLException {
        String consulta = "SELECT p.ID_PLANTA,p.CODIGO,p.NOMBRE_COMUN,"
            + "p.NOMBRE_CIENTIFICO,p.PROPIEDADES_MEDICINALES,p.RIEGO,"
            + "p.LUZ_SOLAR,p.TIPO_SUELO,p.EPOCA_COSECHA,p.HORARIO_COSECHA,"
            + "p.TECNICA_CORTE,COALESCE((SELECT group_concat(pp.PARTE, ',') "
            + "FROM PLANTA_PARTE pp WHERE pp.ID_PLANTA=p.ID_PLANTA),'') AS PARTES "
            + "FROM PLANTA_MEDICINAL p WHERE p.ID_PLANTA=?";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }
                String partesTexto = resultado.getString("PARTES");
                List<String> partes = partesTexto == null
                        || partesTexto.isEmpty()
                    ? List.of() : Arrays.asList(partesTexto.split(","));
                return new PlantaFicha(
                    resultado.getInt("ID_PLANTA"),
                    resultado.getString("CODIGO"),
                    resultado.getString("NOMBRE_COMUN"),
                    resultado.getString("NOMBRE_CIENTIFICO"),
                    resultado.getString("PROPIEDADES_MEDICINALES"),
                    resultado.getString("RIEGO"),
                    resultado.getString("LUZ_SOLAR"),
                    resultado.getString("TIPO_SUELO"),
                    resultado.getString("EPOCA_COSECHA"),
                    resultado.getString("HORARIO_COSECHA"),
                    resultado.getString("TECNICA_CORTE"),
                    partes);
            }
        }
    }

    private Integer buscarIdPorNombreCientifico(String nombre, int excluirId)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT ID_PLANTA FROM PLANTA_MEDICINAL "
                + "WHERE NOMBRE_CIENTIFICO=? COLLATE NOCASE AND ID_PLANTA<>?")) {
            sentencia.setString(1, nombre);
            sentencia.setInt(2, excluirId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? resultado.getInt(1) : null;
            }
        }
    }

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

        validarLongitud(nombreComun, 3, 50, "Nombre común");
        validarLongitud(nombreCientifico, 3, 100, "Nombre científico");
        if (!nombreCientifico.matches(
                "(?U)\\p{L}+\\s+\\p{L}+(?:[\\s-]+\\p{L}+)*")) {
            throw new IllegalArgumentException(
                "Nombre científico: formato Género especie");
        }
        validarLongitud(propiedades, 10, 500, "Propiedades medicinales");
        validarLongitud(riego, 5, 200, "Riego");
        validarLongitud(luzSolar, 5, 200, "Luz solar");
        validarLongitud(tipoSuelo, 5, 200, "Tipo suelo");
        validarLongitud(epocaCosecha, 5, 200, "Época cosecha");
        validarLongitud(horarioCosecha, 5, 200, "Horario cosecha");
        validarLongitud(tecnicaCorte, 5, 200, "Técnica corte");

        Set<String> partesSeleccionadas = new HashSet<>();
        for (String parte : ficha.partes()) {
            String parteNormalizada = limpiar(parte).toUpperCase();
            if (!PARTES_VALIDAS.contains(parteNormalizada)) {
                throw new IllegalArgumentException("Parte inválida: " + parte);
            }
            partesSeleccionadas.add(parteNormalizada);
        }
        if (partesSeleccionadas.isEmpty()) {
            throw new IllegalArgumentException("Seleccione al menos una parte");
        }
        List<String> partes = PARTES_VALIDAS.stream()
            .filter(partesSeleccionadas::contains).toList();
        return new PlantaFicha(
            ficha.id(), ficha.codigo(), nombreComun, nombreCientifico,
            propiedades, riego, luzSolar, tipoSuelo, epocaCosecha,
            horarioCosecha, tecnicaCorte, partes);
    }

    private void insertarPlanta(PlantaFicha ficha) throws SQLException {
        // La ficha y sus partes se guardan juntas para evitar registros parciales.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            int siguienteCodigo;
            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT COUNT(*) + 1 FROM PLANTA_MEDICINAL");
                 ResultSet resultado = consulta.executeQuery()) {
                resultado.next();
                siguienteCodigo = resultado.getInt(1);
            }
            String codigo = "PL-" + String.format("%03d", siguienteCodigo);
            try (PreparedStatement insertar = conexion.prepareStatement(
                    "INSERT INTO PLANTA_MEDICINAL(CODIGO,NOMBRE_COMUN,"
                    + "NOMBRE_CIENTIFICO,PROPIEDADES_MEDICINALES,RIEGO,"
                    + "LUZ_SOLAR,TIPO_SUELO,EPOCA_COSECHA,HORARIO_COSECHA,"
                    + "TECNICA_CORTE,FECHA_CREACION) VALUES(?,?,?,?,?,?,?,?,?,?,?)")) {
                insertar.setString(1, codigo);
                insertar.setString(2, ficha.nombreComun());
                insertar.setString(3, ficha.nombreCientifico());
                insertar.setString(4, ficha.propiedadesMedicinales());
                insertar.setString(5, ficha.riego());
                insertar.setString(6, ficha.luzSolar());
                insertar.setString(7, ficha.tipoSuelo());
                insertar.setString(8, ficha.epocaCosecha());
                insertar.setString(9, ficha.horarioCosecha());
                insertar.setString(10, ficha.tecnicaCorte());
                insertar.setString(11, LocalDateTime.now().toString());
                insertar.executeUpdate();
            }
            int id = siguienteIdInsertado();
            guardarPartes(id, ficha.partes());
            conexion.commit();
        } catch (SQLException | RuntimeException error) {
            revertir(error);
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private void actualizarPlanta(PlantaFicha ficha) throws SQLException {
        if (usuarioId <= 0) {
            throw new IllegalArgumentException("Usuario no válido");
        }
        // También se actualizan las partes; la transacción mantiene ambos cambios unidos.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            try (PreparedStatement actualizar = conexion.prepareStatement(
                    "UPDATE PLANTA_MEDICINAL SET NOMBRE_COMUN=?,"
                    + "NOMBRE_CIENTIFICO=?,PROPIEDADES_MEDICINALES=?,RIEGO=?,"
                    + "LUZ_SOLAR=?,TIPO_SUELO=?,EPOCA_COSECHA=?,"
                    + "HORARIO_COSECHA=?,TECNICA_CORTE=?,FECHA_MODIFICACION=?,"
                    + "ID_USUARIO_MODIFICACION=? WHERE ID_PLANTA=?")) {
                actualizar.setString(1, ficha.nombreComun());
                actualizar.setString(2, ficha.nombreCientifico());
                actualizar.setString(3, ficha.propiedadesMedicinales());
                actualizar.setString(4, ficha.riego());
                actualizar.setString(5, ficha.luzSolar());
                actualizar.setString(6, ficha.tipoSuelo());
                actualizar.setString(7, ficha.epocaCosecha());
                actualizar.setString(8, ficha.horarioCosecha());
                actualizar.setString(9, ficha.tecnicaCorte());
                actualizar.setString(10, LocalDateTime.now().toString());
                actualizar.setInt(11, usuarioId);
                actualizar.setInt(12, ficha.id());
                if (actualizar.executeUpdate() != 1) {
                    throw new IllegalArgumentException(
                        "La planta seleccionada ya no existe");
                }
            }
            try (PreparedStatement borrar = conexion.prepareStatement(
                    "DELETE FROM PLANTA_PARTE WHERE ID_PLANTA=?")) {
                borrar.setInt(1, ficha.id());
                borrar.executeUpdate();
            }
            guardarPartes(ficha.id(), ficha.partes());
            conexion.commit();
        } catch (SQLException | RuntimeException error) {
            revertir(error);
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private int siguienteIdInsertado() throws SQLException {
        try (PreparedStatement consulta =
                conexion.prepareStatement("SELECT last_insert_rowid()");
             ResultSet resultado = consulta.executeQuery()) {
            if (!resultado.next()) {
                throw new SQLException("No se pudo obtener el ID de la planta creada");
            }
            return resultado.getInt(1);
        }
    }

    private void guardarPartes(int plantaId, List<String> partes)
            throws SQLException {
        try (PreparedStatement insertar = conexion.prepareStatement(
                "INSERT INTO PLANTA_PARTE(ID_PLANTA,PARTE) VALUES(?,?)")) {
            for (String parte : partes) {
                insertar.setInt(1, plantaId);
                insertar.setString(2, parte);
                insertar.addBatch();
            }
            insertar.executeBatch();
        }
    }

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

    private void revertir(Exception error) {
        try {
            conexion.rollback();
        } catch (SQLException errorReversion) {
            error.addSuppressed(errorReversion);
        }
    }

    /**
     * Abre el mismo panel para un alta (actual null) o una edición (actual
     * presente). Cancelar devuelve empty; la persistencia se ejecuta al aceptar.
     */
    public Optional<PlantaFicha> solicitarFicha(PlantaFicha actual) {
        RegistrarPlantaJDialog formulario = new RegistrarPlantaJDialog(this);
        formulario.configurar(actual);

        String titulo = actual == null ? "Registrar planta" : "Modificar planta";
        formulario.setTitle(titulo);
        formulario.setVisible(true);
        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }

        return Optional.of(formulario.crearFicha(actual));
    }

    /** Confirma si se debe abrir una ficha existente con nombre repetido. */
    public boolean confirmarEdicionDuplicada() {
        ConfirmacionJDialog confirmacion = new ConfirmacionJDialog(this);
        confirmacion.setTitle("Nombre científico duplicado");
        confirmacion.setPregunta(
            "Planta existente. ¿Modificar la ficha existente?");
        confirmacion.setVisible(true);
        return confirmacion.fueConfirmado();
    }

    /** Confirma una operación completada correctamente. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Muestra errores del catálogo con un título reconocible. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Catálogo de plantas");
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
        modificar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        titulo.setText("Catálogo de plantas medicinales");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Código", "Común", "Científico"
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
        registrar.setText("Registrar ficha (CU-01)");
        registrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                registrarActionPerformed(evento);
            }
        });
        botones.add(registrar);
        modificar.setText("Modificar ficha (CU-02)");
        modificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                modificarActionPerformed(evento);
            }
        });
        botones.add(modificar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton modificar;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
