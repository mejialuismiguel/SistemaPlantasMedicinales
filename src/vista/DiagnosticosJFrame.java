package vista;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.AfeccionOpcion;
import modelo.diagnostico.RegistroDiagnostico;
import modelo.diagnostico.SolicitudDiagnosticoFicha;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;

/** Vista para atender solicitudes de diagnóstico. */
public class DiagnosticosJFrame extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID", "Solicitud", "Lote", "Fecha", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    /** Construye la pantalla de atención de solicitudes pendientes. */
    public DiagnosticosJFrame() {
        initComponents();
        tabla.setModel(modelo);
        tabla.setAutoCreateRowSorter(true);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Conecta las acciones de la pantalla con las operaciones del controlador. */
    public void setAcciones(Runnable alEvaluar, Runnable alSolicitarEvidencia) {
        evaluar.addActionListener(evento -> alEvaluar.run());
        solicitarEvidencia.addActionListener(
            evento -> alSolicitarEvidencia.run());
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

    /** Recoge la afección, el diagnóstico y el tratamiento del formulario. */
    public Optional<RegistroDiagnostico> solicitarDiagnostico(
            SolicitudDiagnosticoPendiente solicitud,
            List<AfeccionOpcion> afecciones) {
        if (afecciones.isEmpty()) {
            mostrarError("La planta de este lote no tiene afecciones asociadas");
            return Optional.empty();
        }
        JTextArea resumen = new JTextArea(
            "Lote: " + solicitud.nombreLote()
            + "\nSíntomas: " + solicitud.sintomas()
            + "\nFotografías: " + solicitud.cantidadFotografias()
            + " (archivos en la carpeta imagenes)",
            4, 42);
        resumen.setEditable(false);
        resumen.setLineWrap(true);
        resumen.setWrapStyleWord(true);
        JComboBox<AfeccionOpcion> selectorAfeccion = new JComboBox<>(
            afecciones.toArray(AfeccionOpcion[]::new));
        JTextArea descripcion = new JTextArea(5, 42);
        descripcion.setLineWrap(true);
        descripcion.setWrapStyleWord(true);
        JTextArea tratamiento = new JTextArea(5, 42);
        tratamiento.setLineWrap(true);
        tratamiento.setWrapStyleWord(true);

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 6, 4, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        agregarCampo(formulario, restricciones, 0, "Datos de solicitud",
            new JScrollPane(resumen));
        agregarCampo(formulario, restricciones, 1, "Afección", selectorAfeccion);
        agregarCampo(formulario, restricciones, 2, "Diagnóstico",
            new JScrollPane(descripcion));
        agregarCampo(formulario, restricciones, 3, "Tratamiento",
            new JScrollPane(tratamiento));

        int confirmacion = JOptionPane.showConfirmDialog(
            this, formulario, "Evaluar " + solicitud.codigo(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirmacion != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }
        AfeccionOpcion afeccion =
            (AfeccionOpcion) selectorAfeccion.getSelectedItem();
        if (afeccion == null) {
            mostrarError("Seleccione una afección");
            return Optional.empty();
        }
        return Optional.of(new RegistroDiagnostico(
            afeccion.id(), descripcion.getText(), tratamiento.getText()));
    }

    /** Recoge la nota que explica qué información debe aportar el agricultor. */
    public Optional<String> solicitarNotaEvidencia(
            SolicitudDiagnosticoPendiente solicitud) {
        JTextArea resumen = new JTextArea(
            "Solicitud: " + solicitud.codigo()
            + "\nLote: " + solicitud.nombreLote()
            + "\nSíntomas: " + solicitud.sintomas(),
            4, 38);
        resumen.setEditable(false);
        resumen.setLineWrap(true);
        resumen.setWrapStyleWord(true);
        JTextArea nota = new JTextArea(6, 38);
        nota.setLineWrap(true);
        nota.setWrapStyleWord(true);

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 6, 4, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        agregarCampo(formulario, restricciones, 0, "Solicitud", new JScrollPane(resumen));
        agregarCampo(formulario, restricciones, 1, "Información requerida",
            new JScrollPane(nota));

        int confirmacion = JOptionPane.showConfirmDialog(
            this, formulario, "Solicitar evidencia adicional",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirmacion != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }
        return Optional.of(nota.getText());
    }

    /** Confirma una operación completada. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Explica errores relacionados con la atención de diagnósticos. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Diagnósticos", JOptionPane.ERROR_MESSAGE);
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

        titulo.setText("Solicitudes pendientes");
        add(titulo, java.awt.BorderLayout.NORTH);

        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        evaluar.setText("Evaluar y emitir (CU-10)");
        botones.add(evaluar);
        solicitarEvidencia.setText("Solicitar más evidencia (CU-11)");
        botones.add(solicitarEvidencia);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    /** Coloca cada etiqueta junto al campo correspondiente del diálogo. */
    private void agregarCampo(JPanel panel, GridBagConstraints restricciones,
            int fila, String etiqueta, java.awt.Component campo) {
        restricciones.gridy = fila;
        restricciones.gridx = 0;
        restricciones.weightx = 0;
        restricciones.weighty = 0;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        panel.add(new JLabel(etiqueta), restricciones);
        restricciones.gridx = 1;
        restricciones.weightx = 1;
        restricciones.weighty = 1;
        restricciones.fill = GridBagConstraints.BOTH;
        panel.add(campo, restricciones);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton evaluar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    private javax.swing.JButton solicitarEvidencia;
    // End of variables declaration//GEN-END:variables
}
