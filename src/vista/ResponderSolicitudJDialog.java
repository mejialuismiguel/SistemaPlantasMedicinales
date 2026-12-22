package vista;

import javax.swing.JDialog;
import modelo.diagnostico.DetalleSolicitudDiagnostico;

/**
 * Diálogo de respuesta del agricultor. La nota del agrónomo es
 * solo lectura y el comentario es opcional; las fotos se eligen fuera del diálogo.
 */
public class ResponderSolicitudJDialog extends JDialog {
    private boolean aceptado;

    /** Crea el formulario e inicializa el ajuste de texto. */
    public ResponderSolicitudJDialog(java.awt.Component parent) {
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


    /** Carga la nota pendiente para que el agricultor la consulte al responder. */
    public void configurar(DetalleSolicitudDiagnostico detalle) {
        areaNota.setText(detalle.notaEvidencia());
    }

    /** Devuelve el comentario opcional que acompañará a las fotografías. */
    public String comentarioIngresado() {
        return areaComentario.getText();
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
        panelNota = new javax.swing.JPanel();
        etiquetaNota = new javax.swing.JLabel();
        scrollNota = new javax.swing.JScrollPane();
        areaNota = new javax.swing.JTextArea();
        panelComentario = new javax.swing.JPanel();
        etiquetaComentario = new javax.swing.JLabel();
        scrollComentario = new javax.swing.JScrollPane();
        areaComentario = new javax.swing.JTextArea();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        panelNota.setLayout(new java.awt.BorderLayout());
        etiquetaNota.setText("Nota del agrónomo");
        panelNota.add(etiquetaNota, java.awt.BorderLayout.NORTH);
        areaNota.setColumns(36);
        areaNota.setRows(4);
        areaNota.setEditable(false);
        areaNota.setLineWrap(true);
        areaNota.setWrapStyleWord(true);
        scrollNota.setViewportView(areaNota);
        panelNota.add(scrollNota, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelNota, java.awt.BorderLayout.NORTH);

        panelComentario.setLayout(new java.awt.BorderLayout());
        etiquetaComentario.setText("Comentario opcional");
        panelComentario.add(etiquetaComentario, java.awt.BorderLayout.NORTH);
        areaComentario.setColumns(36);
        areaComentario.setRows(4);
        areaComentario.setLineWrap(true);
        areaComentario.setWrapStyleWord(true);
        scrollComentario.setViewportView(areaComentario);
        panelComentario.add(scrollComentario, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelComentario, java.awt.BorderLayout.CENTER);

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
    private javax.swing.JTextArea areaComentario;
    private javax.swing.JTextArea areaNota;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JLabel etiquetaComentario;
    private javax.swing.JLabel etiquetaNota;
    private javax.swing.JPanel panelComentario;
    private javax.swing.JPanel panelNota;
    private javax.swing.JScrollPane scrollComentario;
    private javax.swing.JScrollPane scrollNota;
    // End of variables declaration//GEN-END:variables
}
