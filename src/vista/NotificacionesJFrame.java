package vista;

import java.util.List;
import java.util.OptionalInt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import modelo.comun.NotificacionFicha;

/** Vista de notificaciones para los usuarios autenticados. */
public class NotificacionesJFrame extends JPanel {
    private final Connection conexion;
    private final int usuarioId;
    private final DefaultTableModel modelo;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public NotificacionesJFrame() {
        this(null, 0, null);
    }

    /** Prepara la bandeja y carga avisos cuando existe una conexión. */
    public NotificacionesJFrame(Connection conexion, int usuarioId, String rol) {
        this.conexion = conexion;
        this.usuarioId = usuarioId;
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        configurarRol(rol);
        if (conexion != null) {
            try {
                cargarNotificaciones();
            } catch (SQLException error) {
                mostrarError(error.getMessage());
            }
        }
    }

    /** Ajusta el texto de ayuda para que coincida con el rol autenticado. */
    public void configurarRol(String rol) {
        if ("AGRONOMO".equals(rol)) {
            titulo.setText("Bandeja de notificaciones del agrónomo");
            contexto.setText(
                "Avisos de nuevas solicitudes y evidencia recibida de agricultores.");
        } else if ("AGRICULTOR".equals(rol)) {
            titulo.setText("Notificaciones del agricultor");
            contexto.setText(
                "Resultados de diagnóstico y solicitudes de evidencia de sus lotes.");
        } else {
            titulo.setText("Notificaciones");
            contexto.setText("Avisos asociados a su cuenta.");
        }
    }

    /** Actualiza la tabla y el contador de avisos sin leer. */
    public void mostrarNotificaciones(List<NotificacionFicha> notificaciones) {
        modelo.setRowCount(0);
        int sinLeer = 0;
        for (NotificacionFicha notificacion : notificaciones) {
            if (!notificacion.leida()) {
                sinLeer++;
            }
            modelo.addRow(new Object[]{
                notificacion.id(),
                notificacion.tipo(),
                notificacion.mensaje(),
                notificacion.fechaCreacion(),
                notificacion.leida()
                    ? "Leída" : "No leída"
            });
        }
        pendientes.setText("No leídas: " + sinLeer);
        actualizarAccion();
    }

    /** Devuelve solo una fila no leída para evitar repetir la acción. */
    public OptionalInt notificacionSeleccionada() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            mostrarError("Seleccione una notificación no leída");
            return OptionalInt.empty();
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        if ("Leída".equals(modelo.getValueAt(filaModelo, 4))) {
            mostrarError("La notificación seleccionada ya fue leída");
            return OptionalInt.empty();
        }
        return OptionalInt.of((Integer) modelo.getValueAt(filaModelo, 0));
    }

    /** Consulta los avisos de la cuenta autenticada y actualiza la tabla. */
    private void cargarNotificaciones() throws SQLException {
        List<NotificacionFicha> notificaciones = new java.util.ArrayList<>();
        String consulta = "SELECT ID_NOTIFICACION,TIPO,MENSAJE,FECHA_CREACION,"
            + "LEIDA FROM NOTIFICACION WHERE ID_USUARIO_DESTINO=? "
            + "ORDER BY FECHA_CREACION DESC,ID_NOTIFICACION DESC";
        try (PreparedStatement sentencia =
                conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, usuarioId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    notificaciones.add(new NotificacionFicha(
                        resultado.getInt("ID_NOTIFICACION"),
                        resultado.getString("TIPO"),
                        resultado.getString("MENSAJE"),
                        resultado.getString("FECHA_CREACION"),
                        resultado.getInt("LEIDA") != 0));
                }
            }
        }
        mostrarNotificaciones(notificaciones);
    }

    /** Valida la selección y actualiza su estado directamente en la base. */
    private void marcarLeidaActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_marcarLeidaActionPerformed
        OptionalInt seleccion = notificacionSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        String actualizacion = "UPDATE NOTIFICACION SET LEIDA=1,"
            + "FECHA_LECTURA=? WHERE ID_NOTIFICACION=? "
            + "AND ID_USUARIO_DESTINO=? AND LEIDA=0";
        try (PreparedStatement sentencia =
                conexion.prepareStatement(actualizacion)) {
            sentencia.setString(1, LocalDateTime.now().toString());
            sentencia.setInt(2, seleccion.getAsInt());
            sentencia.setInt(3, usuarioId);
            if (sentencia.executeUpdate() != 1) {
                throw new IllegalArgumentException(
                    "La notificación ya fue leída o no pertenece a este usuario");
            }
            cargarNotificaciones();
            mostrarMensaje("Notificación marcada como leída");
        } catch (SQLException | IllegalArgumentException error) {
            try {
                cargarNotificaciones();
            } catch (SQLException errorRecarga) {
                error.addSuppressed(errorRecarga);
                mostrarError("No se pudo actualizar la notificación ni recargar "
                    + "la bandeja: " + error.getMessage());
                return;
            }
            mostrarError(error.getMessage() == null
                ? "No se pudo actualizar la notificación"
                : error.getMessage());
        }
    }//GEN-LAST:event_marcarLeidaActionPerformed

    /** Confirma una operación completada. */
    public void mostrarMensaje(String mensaje) {
        MensajeJDialog dialogo = new MensajeJDialog(this);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Muestra un error de la bandeja de notificaciones. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Notificaciones");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
    }

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        encabezado = new javax.swing.JPanel();
        titulo = new javax.swing.JLabel();
        contexto = new javax.swing.JLabel();
        pendientes = new javax.swing.JLabel();
        scrollTabla = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        botones = new javax.swing.JPanel();
        marcarLeida = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        encabezado.setLayout(new java.awt.BorderLayout());

        titulo.setText("Notificaciones");
        encabezado.add(titulo, java.awt.BorderLayout.NORTH);

        contexto.setText("Avisos asociados a su cuenta.");
        encabezado.add(contexto, java.awt.BorderLayout.CENTER);

        pendientes.setText("No leídas: 0");
        encabezado.add(pendientes, java.awt.BorderLayout.EAST);
        add(encabezado, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Tipo", "Mensaje", "Fecha", "Estado"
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
        tabla.setSelectionMode(
            javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(
            new javax.swing.event.ListSelectionListener() {
                public void valueChanged(ListSelectionEvent evento) {
                    tablaValueChanged(evento);
                }
            });
        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        marcarLeida.setText("Marcar como leída");
        marcarLeida.setEnabled(false);
        marcarLeida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                marcarLeidaActionPerformed(evento);
            }
        });
        botones.add(marcarLeida);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    /** Actualiza la disponibilidad del botón cuando cambia la selección. */
    private void tablaValueChanged(ListSelectionEvent evento) {//GEN-FIRST:event_tablaValueChanged
        if (!evento.getValueIsAdjusting()) {
            actualizarAccion();
        }
    }//GEN-LAST:event_tablaValueChanged

    /** Activa el botón únicamente para una notificación aún no leída. */
    private void actualizarAccion() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            marcarLeida.setEnabled(false);
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        marcarLeida.setEnabled(
            "No leída".equals(modelo.getValueAt(filaModelo, 4)));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JPanel encabezado;
    private javax.swing.JLabel contexto;
    private javax.swing.JLabel pendientes;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    private javax.swing.JButton marcarLeida;
    // End of variables declaration//GEN-END:variables
}
