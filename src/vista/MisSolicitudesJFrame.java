package vista;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import modelo.diagnostico.DetalleSolicitudDiagnostico;
import modelo.diagnostico.RegistroRespuestaEvidencia;
import modelo.diagnostico.SolicitudDiagnosticoFicha;

/** Vista para consultar solicitudes y responder peticiones de evidencia. */
public class MisSolicitudesJFrame extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID", "Solicitud", "Lote", "Estado", "Fecha"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    /** Construye la bandeja privada de solicitudes del agricultor. */
    public MisSolicitudesJFrame() {
        initComponents();
        tabla.setModel(modelo);
        tabla.setAutoCreateRowSorter(true);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Enlaza la consulta del estado y la respuesta a evidencia. */
    public void setAcciones(Runnable alVerEstado, Runnable alResponder) {
        verEstado.addActionListener(evento -> alVerEstado.run());
        responder.addActionListener(evento -> alResponder.run());
    }

    /** Muestra únicamente las solicitudes entregadas por el controlador. */
    public void mostrarSolicitudes(List<SolicitudDiagnosticoFicha> solicitudes) {
        modelo.setRowCount(0);
        for (SolicitudDiagnosticoFicha solicitud : solicitudes) {
            modelo.addRow(new Object[]{
                solicitud.id(), solicitud.codigo(), solicitud.nombreLote(),
                solicitud.estado(), solicitud.fechaSolicitud()
            });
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
        JOptionPane.showMessageDialog(
            this, mensaje, "Solicitud " + detalle.codigo(),
            JOptionPane.INFORMATION_MESSAGE);
    }

    /** Recoge el comentario opcional y las fotos requeridas para responder. */
    public Optional<RegistroRespuestaEvidencia> solicitarRespuesta(
            DetalleSolicitudDiagnostico detalle) {
        if (detalle.notaEvidencia() == null) {
            mostrarError("No se encontró la nota pendiente del agrónomo");
            return Optional.empty();
        }

        JTextArea nota = new JTextArea(detalle.notaEvidencia(), 4, 36);
        nota.setEditable(false);
        nota.setLineWrap(true);
        nota.setWrapStyleWord(true);
        JTextArea comentario = new JTextArea(4, 36);
        comentario.setLineWrap(true);
        comentario.setWrapStyleWord(true);

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(5, 6, 5, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        agregarCampo(formulario, restricciones, 0, "Nota del agrónomo",
            new JScrollPane(nota));
        agregarCampo(formulario, restricciones, 1, "Comentario opcional",
            new JScrollPane(comentario));

        int confirmacion = JOptionPane.showConfirmDialog(
            this, formulario, "Responder solicitud " + detalle.codigo(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirmacion != JOptionPane.OK_OPTION) {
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
            comentario.getText(), fotografias));
    }

    /** Confirma que la operación solicitada terminó correctamente. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Muestra errores relacionados con las solicitudes del usuario. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Mis solicitudes", JOptionPane.ERROR_MESSAGE);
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

        titulo.setText("Mis solicitudes de diagnóstico");
        add(titulo, java.awt.BorderLayout.NORTH);

        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        verEstado.setText("Ver estado / resultado (CU-12)");
        botones.add(verEstado);
        responder.setText("Responder evidencia (CU-12)");
        botones.add(responder);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    /** Alinea el nombre del dato con su control en el formulario. */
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
    private javax.swing.JButton responder;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    private javax.swing.JButton verEstado;
    // End of variables declaration//GEN-END:variables
}
