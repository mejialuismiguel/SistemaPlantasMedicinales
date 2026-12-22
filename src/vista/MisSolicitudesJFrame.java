package vista;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.diagnostico.DetalleSolicitudDiagnostico;
import modelo.diagnostico.RegistroRespuestaEvidencia;
import modelo.diagnostico.SolicitudDiagnosticoFicha;

/** Vista para consultar solicitudes y responder peticiones de evidencia. */
public class MisSolicitudesJFrame extends JPanel {
    private final DefaultTableModel modelo;
    /** Construye la bandeja privada de solicitudes del agricultor. */
    public MisSolicitudesJFrame() {
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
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
        DialogoPersonalizado.mostrarMensaje(
            this, "Solicitud " + detalle.codigo(), mensaje);
    }

    /**
     * Muestra la nota del agrónomo, recoge un comentario opcional y abre el
     * selector de fotografías. Cancelar cualquiera de los pasos no responde
     * la solicitud.
     */
    public Optional<RegistroRespuestaEvidencia> solicitarRespuesta(
            DetalleSolicitudDiagnostico detalle) {
        if (detalle.notaEvidencia() == null) {
            mostrarError("No se encontró la nota pendiente del agrónomo");
            return Optional.empty();
        }

        ResponderSolicitudJPanel formulario = new ResponderSolicitudJPanel();
        formulario.configurar(detalle);

        if (!DialogoPersonalizado.confirmarFormulario(
                this, "Responder solicitud " + detalle.codigo(), formulario)) {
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
            formulario.comentarioIngresado(), fotografias));
    }

    /** Confirma que la operación solicitada terminó correctamente. */
    public void mostrarMensaje(String mensaje) {
        DialogoPersonalizado.mostrarMensaje(this, "Mensaje", mensaje);
    }

    /** Muestra errores relacionados con las solicitudes del usuario. */
    public void mostrarError(String mensaje) {
        DialogoPersonalizado.mostrarError(this, "Mis solicitudes", mensaje);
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

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Solicitud", "Lote", "Estado", "Fecha"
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
        verEstado.setText("Ver estado / resultado (CU-12)");
        botones.add(verEstado);
        responder.setText("Responder evidencia (CU-12)");
        botones.add(responder);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton responder;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    private javax.swing.JButton verEstado;
    // End of variables declaration//GEN-END:variables
}
