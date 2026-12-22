package vista;

import java.util.List;
import javax.swing.JDialog;
import modelo.cultivo.LoteFicha;

/**
 * Diálogo para capturar el lote y los síntomas de una solicitud de diagnóstico.
 * El selector de fotografías se abre después, desde SolicitarDiagnosticoJFrame.
 */
public class DatosSolicitudDiagnosticoJDialog extends JDialog {
    private boolean aceptado;

    /** Crea el formulario e inicia el área de síntomas con ajuste de línea. */
    public DatosSolicitudDiagnosticoJDialog(java.awt.Component parent) {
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


    /** Limita el selector a los lotes disponibles del agricultor actual. */
    public void cargarLotes(List<LoteFicha> lotes) {
        selectorLote.removeAllItems();
        for (LoteFicha lote : lotes) {
            selectorLote.addItem(lote);
        }
    }

    /** Devuelve el lote para asociar la solicitud o null si no hay selección. */
    public LoteFicha loteSeleccionado() {
        return (LoteFicha) selectorLote.getSelectedItem();
    }

    /** Devuelve los síntomas para que el formulario principal los valide. */
    public String sintomasIngresados() {
        return areaSintomas.getText();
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
        panelLote = new javax.swing.JPanel();
        etiquetaLote = new javax.swing.JLabel();
        selectorLote = new javax.swing.JComboBox<>();
        panelSintomas = new javax.swing.JPanel();
        etiquetaSintomas = new javax.swing.JLabel();
        scrollSintomas = new javax.swing.JScrollPane();
        areaSintomas = new javax.swing.JTextArea();
        panelAyuda = new javax.swing.JPanel();
        etiquetaLimite = new javax.swing.JLabel();
        etiquetaFotografias = new javax.swing.JLabel();
        panelBotonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        panelLote.setLayout(new java.awt.BorderLayout());
        etiquetaLote.setText("Lote");
        panelLote.add(etiquetaLote, java.awt.BorderLayout.WEST);
        panelLote.add(selectorLote, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelLote, java.awt.BorderLayout.NORTH);

        panelSintomas.setLayout(new java.awt.BorderLayout());
        etiquetaSintomas.setText("Síntomas observados");
        panelSintomas.add(etiquetaSintomas, java.awt.BorderLayout.NORTH);
        areaSintomas.setColumns(32);
        areaSintomas.setRows(6);
        areaSintomas.setLineWrap(true);
        areaSintomas.setWrapStyleWord(true);
        scrollSintomas.setViewportView(areaSintomas);
        panelSintomas.add(scrollSintomas, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelSintomas, java.awt.BorderLayout.CENTER);

        panelAyuda.setLayout(new java.awt.GridLayout(3, 1));
        etiquetaLimite.setText("Ingrese entre 10 y 500 caracteres.");
        panelAyuda.add(etiquetaLimite);
        etiquetaFotografias.setText(
            "En el siguiente paso adjunte de 1 a 5 imágenes JPG, JPEG o PNG "
            + "de hasta 5 MB cada una.");
        panelAyuda.add(etiquetaFotografias);
        panelBotonesFormulario.setLayout(
            new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        aceptar.setText("Aceptar");
        aceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                aceptarActionPerformed(evento);
            }
        });
        panelBotonesFormulario.add(aceptar);
        cancelar.setText("Cancelar");
        cancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                cancelarActionPerformed(evento);
            }
        });
        panelBotonesFormulario.add(cancelar);
        panelAyuda.add(panelBotonesFormulario);
        getContentPane().add(panelAyuda, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea areaSintomas;
    private javax.swing.JLabel etiquetaFotografias;
    private javax.swing.JLabel etiquetaLimite;
    private javax.swing.JLabel etiquetaLote;
    private javax.swing.JLabel etiquetaSintomas;
    private javax.swing.JButton aceptar;
    private javax.swing.JButton cancelar;
    private javax.swing.JPanel panelAyuda;
    private javax.swing.JPanel panelBotonesFormulario;
    private javax.swing.JPanel panelLote;
    private javax.swing.JPanel panelSintomas;
    private javax.swing.JScrollPane scrollSintomas;
    private javax.swing.JComboBox<LoteFicha> selectorLote;
    // End of variables declaration//GEN-END:variables
}
