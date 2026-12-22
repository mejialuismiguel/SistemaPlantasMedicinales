package vista;

import javax.swing.JDialog;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;

/**
 * Diálogo con el contexto de una solicitud y el campo donde el
 * agrónomo explica qué evidencia adicional necesita.
 */
public class SolicitarEvidenciaJDialog extends JDialog {
    private boolean aceptado;

    /** Crea el formulario y configura el ajuste de texto de sus áreas. */
    public SolicitarEvidenciaJDialog(java.awt.Component parent) {
        super(parent == null ? null
                : javax.swing.SwingUtilities.getWindowAncestor(parent),
            java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    /** Indica si el usuario aceptó el formulario. */
    public boolean fueAceptado() {
        return aceptado;
    }


    /** Carga el resumen de solo lectura para evitar confundir solicitudes. */
    public void configurar(SolicitudDiagnosticoPendiente solicitud) {
        areaResumen.setText(
            "Solicitud: " + solicitud.codigo()
            + "\nLote: " + solicitud.nombreLote()
            + "\nSíntomas: " + solicitud.sintomas());
    }

    /** Devuelve la nota; el formulario principal la guarda tras confirmar. */
    public String notaIngresada() {
        return areaNota.getText();
    }

    private void aceptarActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_aceptarActionPerformed
        aceptado = true;
        dispose();
    }//GEN-LAST:event_aceptarActionPerformed

    private void cancelarActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_cancelarActionPerformed
        dispose();
    }//GEN-LAST:event_cancelarActionPerformed

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        panelResumen = new javax.swing.JPanel();
        etiquetaResumen = new javax.swing.JLabel();
        scrollResumen = new javax.swing.JScrollPane();
        areaResumen = new javax.swing.JTextArea();
        panelNota = new javax.swing.JPanel();
        etiquetaNota = new javax.swing.JLabel();
        scrollNota = new javax.swing.JScrollPane();
        areaNota = new javax.swing.JTextArea();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        panelResumen.setLayout(new java.awt.BorderLayout());
        etiquetaResumen.setText("Solicitud");
        panelResumen.add(etiquetaResumen, java.awt.BorderLayout.NORTH);
        areaResumen.setColumns(38);
        areaResumen.setRows(4);
        areaResumen.setEditable(false);
        areaResumen.setLineWrap(true);
        areaResumen.setWrapStyleWord(true);
        scrollResumen.setViewportView(areaResumen);
        panelResumen.add(scrollResumen, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelResumen, java.awt.BorderLayout.NORTH);

        panelNota.setLayout(new java.awt.BorderLayout());
        etiquetaNota.setText("Información requerida");
        panelNota.add(etiquetaNota, java.awt.BorderLayout.NORTH);
        areaNota.setColumns(38);
        areaNota.setRows(6);
        areaNota.setLineWrap(true);
        areaNota.setWrapStyleWord(true);
        scrollNota.setViewportView(areaNota);
        panelNota.add(scrollNota, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelNota, java.awt.BorderLayout.CENTER);

        botonesFormulario.setLayout(
            new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        aceptar.setText("Aceptar");
        aceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                aceptarActionPerformed(evento);
            }
        });
        botonesFormulario.add(aceptar);
        cancelar.setText("Cancelar");
        cancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                cancelarActionPerformed(evento);
            }
        });
        botonesFormulario.add(cancelar);
        getContentPane().add(botonesFormulario, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea areaNota;
    private javax.swing.JTextArea areaResumen;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JLabel etiquetaNota;
    private javax.swing.JLabel etiquetaResumen;
    private javax.swing.JPanel panelNota;
    private javax.swing.JPanel panelResumen;
    private javax.swing.JScrollPane scrollNota;
    private javax.swing.JScrollPane scrollResumen;
    // End of variables declaration//GEN-END:variables
}
