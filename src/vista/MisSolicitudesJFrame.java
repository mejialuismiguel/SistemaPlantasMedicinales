package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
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
    private final JTable tabla = new JTable(modelo);
    private final JLabel titulo = new JLabel("Mis solicitudes de diagnóstico");
    private final JScrollPane scrollTabla = new JScrollPane(tabla);
    private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JButton verEstado =
        new JButton("Ver estado / resultado (CU-12)");
    private final JButton responder =
        new JButton("Responder evidencia (CU-12)");

    /** Construye la bandeja privada de solicitudes del agricultor. */
    public MisSolicitudesJFrame() {
        initComponents();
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

    /** Configura la tabla y las acciones para consultar y responder solicitudes. */
    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabla.setAutoCreateRowSorter(true);
        add(titulo, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        botones.add(verEstado);
        botones.add(responder);
        add(botones, BorderLayout.SOUTH);
    }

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
}
