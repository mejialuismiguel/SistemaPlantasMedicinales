package vista;

import java.time.LocalDate;
import java.util.List;
import javax.swing.JDialog;
import modelo.catalogo.PlantaOpcion;

/**
 * Diálogo visual para registrar un lote.
 * Solo recoge datos; la vista principal los valida y registra al confirmar.
 */
public class RegistrarLoteJDialog extends JDialog {
    private boolean aceptado;

    /**
     * Crea el formulario. La fecha actual sirve como valor inicial para que
     * el agricultor solo tenga que cambiarla cuando la siembra fue otro día.
     */
    public RegistrarLoteJDialog(java.awt.Component parent) {
        super(parent == null ? null
                : javax.swing.SwingUtilities.getWindowAncestor(parent),
            java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
        campoFechaSiembra.setText(LocalDate.now().toString());
    }

    /** Indica si el usuario aceptó el formulario. */
    public boolean fueAceptado() {
        return aceptado;
    }


    /**
     * Carga las plantas disponibles; su representación legible aparece
     * automáticamente en el selector.
     */
    public void cargarPlantas(List<PlantaOpcion> plantas) {
        selectorPlanta.removeAllItems();
        for (PlantaOpcion planta : plantas) {
            selectorPlanta.addItem(planta);
        }
    }

    /** Devuelve el nombre escrito para que la vista principal construya la ficha. */
    public String nombreIngresado() {
        return campoNombre.getText();
    }

    /** Devuelve la fecha para que la vista principal la valide. */
    public String fechaIngresada() {
        return campoFechaSiembra.getText();
    }

    /** Devuelve la planta seleccionada o null si no se cargaron opciones. */
    public PlantaOpcion plantaSeleccionada() {
        return (PlantaOpcion) selectorPlanta.getSelectedItem();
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
        filaNombre = new javax.swing.JPanel();
        etiquetaNombre = new javax.swing.JLabel();
        campoNombre = new javax.swing.JTextField();
        filaPlanta = new javax.swing.JPanel();
        etiquetaPlanta = new javax.swing.JLabel();
        selectorPlanta = new javax.swing.JComboBox<>();
        filaFecha = new javax.swing.JPanel();
        etiquetaFecha = new javax.swing.JLabel();
        campoFechaSiembra = new javax.swing.JTextField();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        datos.setLayout(new java.awt.BorderLayout());

        filaNombre.setLayout(new java.awt.BorderLayout());
        etiquetaNombre.setText("Nombre del lote");
        filaNombre.add(etiquetaNombre, java.awt.BorderLayout.WEST);
        campoNombre.setColumns(24);
        filaNombre.add(campoNombre, java.awt.BorderLayout.CENTER);
        datos.add(filaNombre, java.awt.BorderLayout.NORTH);

        filaPlanta.setLayout(new java.awt.BorderLayout());
        etiquetaPlanta.setText("Planta");
        filaPlanta.add(etiquetaPlanta, java.awt.BorderLayout.WEST);
        filaPlanta.add(selectorPlanta, java.awt.BorderLayout.CENTER);
        datos.add(filaPlanta, java.awt.BorderLayout.CENTER);

        filaFecha.setLayout(new java.awt.BorderLayout());
        etiquetaFecha.setText("Fecha de siembra (YYYY-MM-DD)");
        filaFecha.add(etiquetaFecha, java.awt.BorderLayout.WEST);
        campoFechaSiembra.setColumns(12);
        filaFecha.add(campoFechaSiembra, java.awt.BorderLayout.CENTER);
        datos.add(filaFecha, java.awt.BorderLayout.SOUTH);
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
    private javax.swing.JTextField campoFechaSiembra;
    private javax.swing.JTextField campoNombre;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JPanel datos;
    private javax.swing.JLabel etiquetaFecha;
    private javax.swing.JLabel etiquetaNombre;
    private javax.swing.JLabel etiquetaPlanta;
    private javax.swing.JPanel filaFecha;
    private javax.swing.JPanel filaNombre;
    private javax.swing.JPanel filaPlanta;
    private javax.swing.JComboBox<PlantaOpcion> selectorPlanta;
    // End of variables declaration//GEN-END:variables
}
