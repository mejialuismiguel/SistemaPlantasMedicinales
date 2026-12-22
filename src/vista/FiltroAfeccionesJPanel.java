package vista;

import javax.swing.JPanel;

/** Formulario visual para capturar el texto de búsqueda del catálogo. */
public class FiltroAfeccionesJPanel extends JPanel implements FormularioModal {
    private Runnable accionAceptar = () -> {};
    private Runnable accionCancelar = () -> {};

    /** Crea el campo de búsqueda diseñado en NetBeans. */
    public FiltroAfeccionesJPanel() {
        initComponents();
        aceptar.addActionListener(evento -> accionAceptar.run());
        cancelar.addActionListener(evento -> accionCancelar.run());
    }

    @Override
    public void conectarAcciones(Runnable aceptar, Runnable cancelar) {
        accionAceptar = aceptar;
        accionCancelar = cancelar;
    }

    /** Devuelve el filtro escrito por el usuario. */
    public String filtroIngresado() {
        return campoFiltro.getText();
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        etiquetaFiltro = new javax.swing.JLabel();
        campoFiltro = new javax.swing.JTextField();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(8, 8));

        etiquetaFiltro.setText("Nombre o parte del nombre de la afección:");
        add(etiquetaFiltro, java.awt.BorderLayout.NORTH);
        add(campoFiltro, java.awt.BorderLayout.CENTER);

        botonesFormulario.setLayout(
            new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        aceptar.setText("Aceptar");
        botonesFormulario.add(aceptar);
        cancelar.setText("Cancelar");
        botonesFormulario.add(cancelar);
        add(botonesFormulario, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField campoFiltro;
    private javax.swing.JLabel etiquetaFiltro;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    // End of variables declaration//GEN-END:variables
}
