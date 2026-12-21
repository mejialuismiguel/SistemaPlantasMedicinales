package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import modelo.comun.NotificacionFicha;

/** Vista de notificaciones para los usuarios autenticados. */
public class NotificacionesJFrame extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID", "Tipo", "Mensaje", "Fecha", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    private final JTable tabla = new JTable(modelo);
    private final JLabel titulo = new JLabel("Notificaciones");
        private final JLabel contexto = new JLabel();
        private final JLabel pendientes = new JLabel("No leídas: 0");
        private final JPanel encabezado = new JPanel(new BorderLayout(8, 4));
    private final JScrollPane scrollTabla = new JScrollPane(tabla);
    private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JButton marcarLeida = new JButton("Marcar como leída");

    /** Prepara la bandeja de avisos y sus controles. */
    public NotificacionesJFrame() {
        initComponents();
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

    /** Conecta la acción del botón con el controlador. */
    public void setAccionMarcarLeida(Runnable accion) {
        marcarLeida.addActionListener(evento -> accion.run());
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

    /** Confirma una operación completada. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Muestra un error de la bandeja de notificaciones. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Notificaciones", JOptionPane.ERROR_MESSAGE);
    }

    /** Organiza la cabecera, tabla y acción de marcar como leída. */
    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(
            this::seleccionCambiada);
        marcarLeida.setEnabled(false);
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(contexto, BorderLayout.CENTER);
        encabezado.add(pendientes, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        botones.add(marcarLeida);
        add(botones, BorderLayout.SOUTH);
    }

    /** Actualiza la disponibilidad del botón cuando cambia la selección. */
    private void seleccionCambiada(ListSelectionEvent evento) {
        if (!evento.getValueIsAdjusting()) {
            actualizarAccion();
        }
    }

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
}
