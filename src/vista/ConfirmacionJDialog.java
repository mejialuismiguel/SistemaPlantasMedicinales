package vista;

import java.awt.Component;
import java.awt.Dialog;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;

/** Diálogo diseñado para pedir una respuesta afirmativa o negativa. */
public class ConfirmacionJDialog extends JDialog {
    private boolean confirmado;

    public ConfirmacionJDialog(Component parent) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent),
            Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    /** Define la pregunta que debe responder el usuario. */
    public void setPregunta(String texto) {
        pregunta.setText(texto);
        pregunta.setCaretPosition(0);
        pack();
        setLocationRelativeTo(getOwner());
    }

    /** Indica si el usuario eligió Sí. */
    public boolean fueConfirmado() {
        return confirmado;
    }

    private void siActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_siActionPerformed
        confirmado = true;
        dispose();
    }//GEN-LAST:event_siActionPerformed

    private void noActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_noActionPerformed
        dispose();
    }//GEN-LAST:event_noActionPerformed

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollPregunta = new javax.swing.JScrollPane();
        pregunta = new javax.swing.JTextArea();
        botones = new javax.swing.JPanel();
        si = new javax.swing.JButton();
        no = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Confirmar");
        getContentPane().setLayout(new java.awt.BorderLayout(8, 8));

        pregunta.setEditable(false);
        pregunta.setColumns(42);
        pregunta.setLineWrap(true);
        pregunta.setRows(4);
        pregunta.setWrapStyleWord(true);
        scrollPregunta.setViewportView(pregunta);
        getContentPane().add(scrollPregunta, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        si.setText("Sí");
        si.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                siActionPerformed(evento);
            }
        });
        botones.add(si);
        no.setText("No");
        no.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                noActionPerformed(evento);
            }
        });
        botones.add(no);
        getContentPane().add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton no;
    private javax.swing.JTextArea pregunta;
    private javax.swing.JScrollPane scrollPregunta;
    private javax.swing.JButton si;
    // End of variables declaration//GEN-END:variables
}
