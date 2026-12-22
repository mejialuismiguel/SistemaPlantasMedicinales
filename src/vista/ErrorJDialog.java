package vista;

import java.awt.Component;
import java.awt.Dialog;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;

/** Diálogo diseñado para explicar un error y permitir que el usuario lo cierre. */
public class ErrorJDialog extends JDialog {
    public ErrorJDialog(Component parent) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent),
            Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    /** Coloca la descripción del error para mostrarla en el formulario. */
    public void setMensaje(String texto) {
        mensaje.setText(texto);
        mensaje.setCaretPosition(0);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void cerrarActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_cerrarActionPerformed
        dispose();
    }//GEN-LAST:event_cerrarActionPerformed

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        etiquetaError = new javax.swing.JLabel();
        scrollMensaje = new javax.swing.JScrollPane();
        mensaje = new javax.swing.JTextArea();
        botones = new javax.swing.JPanel();
        cerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Error");
        getContentPane().setLayout(new java.awt.BorderLayout(8, 8));

        etiquetaError.setText("Se produjo un error:");
        getContentPane().add(etiquetaError, java.awt.BorderLayout.NORTH);

        mensaje.setEditable(false);
        mensaje.setColumns(42);
        mensaje.setLineWrap(true);
        mensaje.setRows(5);
        mensaje.setWrapStyleWord(true);
        scrollMensaje.setViewportView(mensaje);
        getContentPane().add(scrollMensaje, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        cerrar.setText("Cerrar");
        cerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                cerrarActionPerformed(evento);
            }
        });
        botones.add(cerrar);
        getContentPane().add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton cerrar;
    private javax.swing.JLabel etiquetaError;
    private javax.swing.JTextArea mensaje;
    private javax.swing.JScrollPane scrollMensaje;
    // End of variables declaration//GEN-END:variables
}
