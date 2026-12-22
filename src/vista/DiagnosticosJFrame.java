package vista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.AfeccionOpcion;
import modelo.diagnostico.RegistroDiagnostico;
import modelo.diagnostico.SolicitudDiagnosticoFicha;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;

/** Vista para atender solicitudes de diagnóstico. */
public class DiagnosticosJFrame extends JPanel {
    private final Connection conexion;
    private final int agronomoId;
    private final DefaultTableModel modelo;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public DiagnosticosJFrame() {
        this(null, 0);
    }

    /** Prepara la bandeja y carga solicitudes cuando existe una conexión. */
    public DiagnosticosJFrame(Connection conexion, int agronomoId) {
        this.conexion = conexion;
        this.agronomoId = agronomoId;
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

    /** Presenta las solicitudes que un agrónomo puede atender. */
    public void mostrarSolicitudes(List<SolicitudDiagnosticoFicha> solicitudes) {
        modelo.setRowCount(0);
        for (SolicitudDiagnosticoFicha solicitud : solicitudes) {
            modelo.addRow(new Object[]{
                solicitud.id(), solicitud.codigo(), solicitud.nombreLote(),
                solicitud.fechaSolicitud(), solicitud.estado()
            });
        }
    }

    private void cargarSolicitudes() throws SQLException {
        List<SolicitudDiagnosticoFicha> solicitudes = new ArrayList<>();
        String consulta = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.ESTADO,"
            + "s.FECHA_SOLICITUD FROM SOLICITUD_DIAGNOSTICO s "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
            + "WHERE s.ESTADO='PENDIENTE' ORDER BY s.FECHA_SOLICITUD";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                solicitudes.add(new SolicitudDiagnosticoFicha(
                    resultado.getInt("ID_SOLICITUD"),
                    resultado.getString("CODIGO"),
                    resultado.getString("NOMBRE"),
                    resultado.getString("ESTADO"),
                    resultado.getString("FECHA_SOLICITUD")));
            }
        }
        mostrarSolicitudes(solicitudes);
    }

    /**
     * Comprueba que la solicitud siga pendiente, valida el diagnóstico y guarda
     * el resultado antes de actualizar la bandeja.
     */
    private void evaluarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_evaluarActionPerformed
        OptionalInt seleccion = solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            SolicitudDiagnosticoPendiente solicitud =
                obtenerPendiente(seleccion.getAsInt());
            List<AfeccionOpcion> afecciones =
                listarAfecciones(solicitud.plantaId());
            Optional<RegistroDiagnostico> registro =
                solicitarDiagnostico(solicitud, afecciones);
            if (registro.isEmpty()) {
                return;
            }
            RegistroDiagnostico datos = registro.get();
            String descripcion = limpiar(datos.descripcion(), "el diagnóstico");
            String tratamiento = limpiar(datos.tratamiento(), "el tratamiento");
            validarLongitud(descripcion, 10, 1000, "Diagnóstico");
            validarLongitud(tratamiento, 10, 1000, "Tratamiento");
            if (agronomoId <= 0 || datos.afeccionId() <= 0) {
                throw new IllegalArgumentException(
                    "Seleccione una solicitud y una afección");
            }
            guardarDiagnostico(
                solicitud.id(), datos.afeccionId(), descripcion, tratamiento);
            cargarSolicitudes();
            mostrarMensaje("Diagnóstico registrado correctamente");
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo registrar el diagnóstico" : error.getMessage());
        }
    }//GEN-LAST:event_evaluarActionPerformed

    /**
     * Recoge y valida la nota adicional; al confirmar, la vista guarda la
     * solicitud de evidencia y actualiza la lista.
     */
    private void solicitarEvidenciaActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_solicitarEvidenciaActionPerformed
        OptionalInt seleccion = solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            SolicitudDiagnosticoPendiente solicitud =
                obtenerPendiente(seleccion.getAsInt());
            Optional<String> notaSolicitada = solicitarNotaEvidencia(solicitud);
            if (notaSolicitada.isEmpty()) {
                return;
            }
            String nota = limpiar(notaSolicitada.get(), "la nota");
            validarLongitud(nota, 10, 300, "Nota");
            if (agronomoId <= 0) {
                throw new IllegalArgumentException("Agrónomo no válido");
            }
            guardarSolicitudEvidencia(solicitud.id(), nota);
            cargarSolicitudes();
            mostrarMensaje("Solicitud de evidencia enviada");
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError(error.getMessage() == null
                ? "No se pudo solicitar evidencia" : error.getMessage());
        }
    }//GEN-LAST:event_solicitarEvidenciaActionPerformed

    private SolicitudDiagnosticoPendiente obtenerPendiente(int solicitudId)
            throws SQLException {
        String consulta = "SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,l.ID_PLANTA,"
            + "s.DESCRIPCION_SINTOMAS,s.FECHA_SOLICITUD,"
            + "(SELECT COUNT(*) FROM FOTOGRAFIA f "
            + "WHERE f.ID_SOLICITUD=s.ID_SOLICITUD) AS CANTIDAD_FOTOGRAFIAS "
            + "FROM SOLICITUD_DIAGNOSTICO s "
            + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
            + "WHERE s.ID_SOLICITUD=? AND s.ESTADO='PENDIENTE'";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, solicitudId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException(
                        "La solicitud ya no está pendiente o no existe");
                }
                return new SolicitudDiagnosticoPendiente(
                    resultado.getInt("ID_SOLICITUD"),
                    resultado.getString("CODIGO"),
                    resultado.getString("NOMBRE"),
                    resultado.getInt("ID_PLANTA"),
                    resultado.getString("DESCRIPCION_SINTOMAS"),
                    resultado.getString("FECHA_SOLICITUD"),
                    resultado.getInt("CANTIDAD_FOTOGRAFIAS"));
            }
        }
    }

    private List<AfeccionOpcion> listarAfecciones(int plantaId)
            throws SQLException {
        List<AfeccionOpcion> afecciones = new ArrayList<>();
        String consulta = "SELECT a.ID_AFECCION,a.NOMBRE,a.TIPO "
            + "FROM PLAGA_ENFERMEDAD a JOIN PLANTA_AFECCION pa "
            + "ON pa.ID_AFECCION=a.ID_AFECCION WHERE pa.ID_PLANTA=? "
            + "ORDER BY a.NOMBRE,a.ID_AFECCION";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, plantaId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    afecciones.add(new AfeccionOpcion(
                        resultado.getInt("ID_AFECCION"),
                        resultado.getString("NOMBRE"),
                        resultado.getString("TIPO")));
                }
            }
        }
        return afecciones;
    }

    private void guardarDiagnostico(int solicitudId, int afeccionId,
            String descripcion, String tratamiento) throws SQLException {
        // Diagnóstico, estado y notificación se confirman juntos o se revierten juntos.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            SolicitudDiagnosticoPendiente solicitud =
                obtenerPendiente(solicitudId);
            try (PreparedStatement comprobar = conexion.prepareStatement(
                    "SELECT 1 FROM PLANTA_AFECCION "
                    + "WHERE ID_PLANTA=? AND ID_AFECCION=?")) {
                comprobar.setInt(1, solicitud.plantaId());
                comprobar.setInt(2, afeccionId);
                try (ResultSet resultado = comprobar.executeQuery()) {
                    if (!resultado.next()) {
                        throw new IllegalArgumentException(
                            "La afección no está asociada con la planta del lote");
                    }
                }
            }
            try (PreparedStatement comprobar = conexion.prepareStatement(
                    "SELECT 1 FROM DIAGNOSTICO WHERE ID_SOLICITUD=?")) {
                comprobar.setInt(1, solicitudId);
                try (ResultSet resultado = comprobar.executeQuery()) {
                    if (resultado.next()) {
                        throw new IllegalArgumentException(
                            "La solicitud ya tiene un diagnóstico");
                    }
                }
            }

            String fecha = LocalDateTime.now().toString();
            try (PreparedStatement insertar = conexion.prepareStatement(
                    "INSERT INTO DIAGNOSTICO(ID_SOLICITUD,ID_AGRONOMO,"
                    + "ID_AFECCION,DESCRIPCION_DIAGNOSTICO,TRATAMIENTO,"
                    + "FECHA_DIAGNOSTICO) VALUES(?,?,?,?,?,?)")) {
                insertar.setInt(1, solicitudId);
                insertar.setInt(2, agronomoId);
                insertar.setInt(3, afeccionId);
                insertar.setString(4, descripcion);
                insertar.setString(5, tratamiento);
                insertar.setString(6, fecha);
                insertar.executeUpdate();
            }
            if (cambiarEstadoPendiente(
                    solicitudId, "DIAGNOSTICADA") != 1) {
                throw new IllegalArgumentException(
                    "La solicitud ya fue atendida");
            }
            int agricultorId = agricultorDeSolicitud(solicitudId);
            insertarNotificacion(agricultorId, solicitudId, "DIAGNOSTICADA",
                "Diagnóstico disponible para SD-" + solicitudId, fecha);
            conexion.commit();
        } catch (SQLException | RuntimeException error) {
            revertir(error);
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private void guardarSolicitudEvidencia(int solicitudId, String nota)
            throws SQLException {
        // La petición de evidencia y el cambio de estado forman una sola operación.
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            obtenerPendiente(solicitudId);
            String fecha = LocalDateTime.now().toString();
            try (PreparedStatement insertar = conexion.prepareStatement(
                    "INSERT INTO SOLICITUD_EVIDENCIA(ID_SOLICITUD,ID_AGRONOMO,"
                    + "NOTA,FECHA_SOLICITUD) VALUES(?,?,?,?)")) {
                insertar.setInt(1, solicitudId);
                insertar.setInt(2, agronomoId);
                insertar.setString(3, nota);
                insertar.setString(4, fecha);
                insertar.executeUpdate();
            }
            if (cambiarEstadoPendiente(
                    solicitudId, "REQUIERE_INFORMACION") != 1) {
                throw new IllegalArgumentException(
                    "La solicitud ya fue atendida");
            }
            int agricultorId = agricultorDeSolicitud(solicitudId);
            insertarNotificacion(agricultorId, solicitudId,
                "REQUIERE_INFORMACION", nota, fecha);
            conexion.commit();
        } catch (SQLException | RuntimeException error) {
            revertir(error);
            throw error;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private int cambiarEstadoPendiente(int solicitudId, String estado)
            throws SQLException {
        try (PreparedStatement actualizar = conexion.prepareStatement(
                "UPDATE SOLICITUD_DIAGNOSTICO SET ESTADO=? "
                + "WHERE ID_SOLICITUD=? AND ESTADO='PENDIENTE'")) {
            actualizar.setString(1, estado);
            actualizar.setInt(2, solicitudId);
            return actualizar.executeUpdate();
        }
    }

    private int agricultorDeSolicitud(int solicitudId) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                "SELECT l.ID_AGRICULTOR FROM SOLICITUD_DIAGNOSTICO s "
                + "JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE "
                + "WHERE s.ID_SOLICITUD=?")) {
            consulta.setInt(1, solicitudId);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException(
                        "No se encontró el agricultor de la solicitud");
                }
                return resultado.getInt(1);
            }
        }
    }

    private void insertarNotificacion(int usuarioDestino, int solicitudId,
            String tipo, String mensaje, String fecha) throws SQLException {
        try (PreparedStatement insertar = conexion.prepareStatement(
                "INSERT INTO NOTIFICACION(ID_USUARIO_DESTINO,ID_SOLICITUD,"
                + "TIPO,MENSAJE,FECHA_CREACION) VALUES(?,?,?,?,?)")) {
            insertar.setInt(1, usuarioDestino);
            insertar.setInt(2, solicitudId);
            insertar.setString(3, tipo);
            insertar.setString(4, mensaje);
            insertar.setString(5, fecha);
            insertar.executeUpdate();
        }
    }

    private String limpiar(String valor, String nombreCampo) {
        if (valor == null) {
            throw new IllegalArgumentException("Complete " + nombreCampo);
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

    /** Devuelve el ID seleccionado; las tablas pueden ordenarse visualmente. */
    public OptionalInt solicitudSeleccionada() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            mostrarError("Seleccione una solicitud pendiente");
            return OptionalInt.empty();
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return OptionalInt.of((Integer) modelo.getValueAt(filaModelo, 0));
    }

    /**
     * Muestra el contexto de la solicitud, recoge afección, diagnóstico y
     * tratamiento, y devuelve los datos solo al confirmar.
     */
    public Optional<RegistroDiagnostico> solicitarDiagnostico(
            SolicitudDiagnosticoPendiente solicitud,
            List<AfeccionOpcion> afecciones) {
        if (afecciones.isEmpty()) {
            mostrarError("La planta de este lote no tiene afecciones asociadas");
            return Optional.empty();
        }
        EvaluarDiagnosticoJDialog formulario =
            new EvaluarDiagnosticoJDialog(this);
        formulario.configurar(solicitud, afecciones);
        formulario.setTitle("Evaluar " + solicitud.codigo());
        formulario.setVisible(true);

        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }
        AfeccionOpcion afeccion = formulario.afeccionSeleccionada();
        if (afeccion == null) {
            mostrarError("Seleccione una afección");
            return Optional.empty();
        }
        return Optional.of(new RegistroDiagnostico(
            afeccion.id(), formulario.descripcionIngresada(),
            formulario.tratamientoIngresado()));
    }

    /**
     * Abre el panel con los datos de la solicitud y captura la nota para el
     * agricultor. Una cancelación no envía la petición.
     */
    public Optional<String> solicitarNotaEvidencia(
            SolicitudDiagnosticoPendiente solicitud) {
        SolicitarEvidenciaJDialog formulario =
            new SolicitarEvidenciaJDialog(this);
        formulario.configurar(solicitud);
        formulario.setTitle("Solicitar evidencia adicional");
        formulario.setVisible(true);

        if (!formulario.fueAceptado()) {
            return Optional.empty();
        }
        return Optional.of(formulario.notaIngresada());
    }

    /** Confirma una operación completada. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Explica errores relacionados con la atención de diagnósticos. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Diagnósticos");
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
        evaluar = new javax.swing.JButton();
        solicitarEvidencia = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        titulo.setText("Solicitudes pendientes");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Solicitud", "Lote", "Fecha", "Estado"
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
        evaluar.setText("Evaluar y emitir (CU-10)");
        evaluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                evaluarActionPerformed(evento);
            }
        });
        botones.add(evaluar);
        solicitarEvidencia.setText("Solicitar más evidencia (CU-11)");
        solicitarEvidencia.addActionListener(
            new java.awt.event.ActionListener() {
                public void actionPerformed(
                        java.awt.event.ActionEvent evento) {
                    solicitarEvidenciaActionPerformed(evento);
                }
            });
        botones.add(solicitarEvidencia);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton evaluar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    private javax.swing.JButton solicitarEvidencia;
    // End of variables declaration//GEN-END:variables
}
