package vista;

import java.time.LocalDate;
import java.util.List;
import javax.swing.JDialog;
import modelo.cultivo.EtapaOpcion;
import modelo.cultivo.LoteFicha;

/**
 * Diálogo de captura de avances. La elección de una fotografía ocurre
 * después, desde AvancesJFrame, porque utiliza el selector de archivos del sistema.
 */
public class RegistrarAvanceJDialog extends JDialog {
    private boolean aceptado;

    /** Crea el formulario y propone hoy como fecha de observación inicial. */
    public RegistrarAvanceJDialog(java.awt.Component parent) {
        super(parent == null ? null
                : javax.swing.SwingUtilities.getWindowAncestor(parent),
            java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
        campoFecha.setText(LocalDate.now().toString());
    }

    /** Indica si el usuario aceptó el formulario. */
    public boolean fueAceptado() {
        return aceptado;
    }


    /**
     * Carga solo los lotes del agricultor y las etapas activas que entrega
     * el formulario principal para esta operación.
     */
    public void cargarOpciones(List<LoteFicha> lotes, List<EtapaOpcion> etapas) {
        selectorLote.removeAllItems();
        for (LoteFicha lote : lotes) {
            selectorLote.addItem(lote);
        }
        selectorEtapa.removeAllItems();
        for (EtapaOpcion etapa : etapas) {
            selectorEtapa.addItem(etapa);
        }
    }

    /** Devuelve el lote seleccionado o null si no hay opciones. */
    public LoteFicha loteSeleccionado() {
        return (LoteFicha) selectorLote.getSelectedItem();
    }

    /** Devuelve la etapa seleccionada o null si no hay opciones. */
    public EtapaOpcion etapaSeleccionada() {
        return (EtapaOpcion) selectorEtapa.getSelectedItem();
    }

    /** Devuelve la fecha ingresada para que el formulario principal la valide. */
    public String fechaIngresada() {
        return campoFecha.getText();
    }

    /** Devuelve la altura ingresada como texto para validarla en el formulario. */
    public String alturaIngresada() {
        return campoAltura.getText();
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
        datos = new javax.swing.JPanel();
        etiquetaLote = new javax.swing.JLabel();
        selectorLote = new javax.swing.JComboBox<>();
        etiquetaFecha = new javax.swing.JLabel();
        campoFecha = new javax.swing.JTextField();
        etiquetaAltura = new javax.swing.JLabel();
        campoAltura = new javax.swing.JTextField();
        etiquetaEtapa = new javax.swing.JLabel();
        selectorEtapa = new javax.swing.JComboBox<>();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        datos.setLayout(new java.awt.GridLayout(4, 2, 8, 4));

        etiquetaLote.setText("Lote");
        datos.add(etiquetaLote);
        datos.add(selectorLote);

        etiquetaFecha.setText("Fecha de observación (YYYY-MM-DD)");
        datos.add(etiquetaFecha);
        campoFecha.setColumns(12);
        datos.add(campoFecha);

        etiquetaAltura.setText("Altura promedio (cm)");
        datos.add(etiquetaAltura);
        campoAltura.setColumns(12);
        datos.add(campoAltura);

        etiquetaEtapa.setText("Etapa fenológica");
        datos.add(etiquetaEtapa);
        datos.add(selectorEtapa);
        getContentPane().add(datos, java.awt.BorderLayout.CENTER);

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
    private javax.swing.JTextField campoAltura;
    private javax.swing.JTextField campoFecha;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JPanel datos;
    private javax.swing.JLabel etiquetaAltura;
    private javax.swing.JLabel etiquetaEtapa;
    private javax.swing.JLabel etiquetaFecha;
    private javax.swing.JLabel etiquetaLote;
    private javax.swing.JComboBox<EtapaOpcion> selectorEtapa;
    private javax.swing.JComboBox<LoteFicha> selectorLote;
    // End of variables declaration//GEN-END:variables
}
