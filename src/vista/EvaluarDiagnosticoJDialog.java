package vista;

import java.util.List;
import javax.swing.JDialog;
import modelo.catalogo.AfeccionOpcion;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;

/**
 * Diálogo de evaluación: muestra el contexto de la solicitud y recoge la
 * afección, la descripción diagnóstica y el tratamiento.
 */
public class EvaluarDiagnosticoJDialog extends JDialog {
    private boolean aceptado;

    /** Crea el formulario e inicializa las áreas de texto. */
    public EvaluarDiagnosticoJDialog(java.awt.Component parent) {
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


    /**
     * Muestra los datos de solo lectura y limita el selector a las afecciones
     * consultadas para la planta de esa solicitud.
     */
    public void configurar(SolicitudDiagnosticoPendiente solicitud,
            List<AfeccionOpcion> afecciones) {
        areaResumen.setText(
            "Lote: " + solicitud.nombreLote()
            + "\nSíntomas: " + solicitud.sintomas()
            + "\nFotografías: " + solicitud.cantidadFotografias()
            + " (archivos en la carpeta imagenes)");
        selectorAfeccion.removeAllItems();
        for (AfeccionOpcion afeccion : afecciones) {
            selectorAfeccion.addItem(afeccion);
        }
    }

    /** Devuelve la opción elegida para que la vista construya el registro. */
    public AfeccionOpcion afeccionSeleccionada() {
        return (AfeccionOpcion) selectorAfeccion.getSelectedItem();
    }

    /** Devuelve la descripción; no ejecuta reglas ni guarda el diagnóstico. */
    public String descripcionIngresada() {
        return areaDescripcion.getText();
    }

    /** Devuelve el tratamiento para incluirlo en el registro del diagnóstico. */
    public String tratamientoIngresado() {
        return areaTratamiento.getText();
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
        panelEvaluacion = new javax.swing.JPanel();
        filaAfeccion = new javax.swing.JPanel();
        etiquetaAfeccion = new javax.swing.JLabel();
        selectorAfeccion = new javax.swing.JComboBox<>();
        panelDescripcion = new javax.swing.JPanel();
        etiquetaDescripcion = new javax.swing.JLabel();
        scrollDescripcion = new javax.swing.JScrollPane();
        areaDescripcion = new javax.swing.JTextArea();
        panelTratamiento = new javax.swing.JPanel();
        etiquetaTratamiento = new javax.swing.JLabel();
        scrollTratamiento = new javax.swing.JScrollPane();
        areaTratamiento = new javax.swing.JTextArea();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        panelResumen.setLayout(new java.awt.BorderLayout());
        etiquetaResumen.setText("Datos de solicitud");
        panelResumen.add(etiquetaResumen, java.awt.BorderLayout.NORTH);
        areaResumen.setColumns(42);
        areaResumen.setRows(4);
        areaResumen.setEditable(false);
        areaResumen.setLineWrap(true);
        areaResumen.setWrapStyleWord(true);
        scrollResumen.setViewportView(areaResumen);
        panelResumen.add(scrollResumen, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelResumen, java.awt.BorderLayout.NORTH);

        panelEvaluacion.setLayout(new java.awt.BorderLayout());
        filaAfeccion.setLayout(new java.awt.BorderLayout());
        etiquetaAfeccion.setText("Afección");
        filaAfeccion.add(etiquetaAfeccion, java.awt.BorderLayout.WEST);
        filaAfeccion.add(selectorAfeccion, java.awt.BorderLayout.CENTER);
        panelEvaluacion.add(filaAfeccion, java.awt.BorderLayout.NORTH);

        panelDescripcion.setLayout(new java.awt.BorderLayout());
        etiquetaDescripcion.setText("Diagnóstico");
        panelDescripcion.add(etiquetaDescripcion, java.awt.BorderLayout.NORTH);
        areaDescripcion.setColumns(42);
        areaDescripcion.setRows(5);
        areaDescripcion.setLineWrap(true);
        areaDescripcion.setWrapStyleWord(true);
        scrollDescripcion.setViewportView(areaDescripcion);
        panelDescripcion.add(scrollDescripcion, java.awt.BorderLayout.CENTER);
        panelEvaluacion.add(panelDescripcion, java.awt.BorderLayout.CENTER);

        panelTratamiento.setLayout(new java.awt.BorderLayout());
        etiquetaTratamiento.setText("Tratamiento");
        panelTratamiento.add(etiquetaTratamiento, java.awt.BorderLayout.NORTH);
        areaTratamiento.setColumns(42);
        areaTratamiento.setRows(5);
        areaTratamiento.setLineWrap(true);
        areaTratamiento.setWrapStyleWord(true);
        scrollTratamiento.setViewportView(areaTratamiento);
        panelTratamiento.add(scrollTratamiento, java.awt.BorderLayout.CENTER);
        panelEvaluacion.add(panelTratamiento, java.awt.BorderLayout.SOUTH);
        getContentPane().add(panelEvaluacion, java.awt.BorderLayout.CENTER);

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
    private javax.swing.JTextArea areaDescripcion;
    private javax.swing.JTextArea areaResumen;
    private javax.swing.JTextArea areaTratamiento;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JLabel etiquetaAfeccion;
    private javax.swing.JLabel etiquetaDescripcion;
    private javax.swing.JLabel etiquetaResumen;
    private javax.swing.JLabel etiquetaTratamiento;
    private javax.swing.JPanel filaAfeccion;
    private javax.swing.JPanel panelDescripcion;
    private javax.swing.JPanel panelEvaluacion;
    private javax.swing.JPanel panelResumen;
    private javax.swing.JPanel panelTratamiento;
    private javax.swing.JScrollPane scrollDescripcion;
    private javax.swing.JScrollPane scrollResumen;
    private javax.swing.JScrollPane scrollTratamiento;
    private javax.swing.JComboBox<AfeccionOpcion> selectorAfeccion;
    // End of variables declaration//GEN-END:variables
}
