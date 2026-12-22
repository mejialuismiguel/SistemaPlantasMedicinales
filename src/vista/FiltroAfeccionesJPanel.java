package vista;

import javax.swing.JPanel;

/** Formulario visual para capturar el texto de búsqueda del catálogo. */
public class FiltroAfeccionesJPanel extends JPanel {
    /** Crea el campo de búsqueda diseñado en NetBeans. */
    public FiltroAfeccionesJPanel() {
        initComponents();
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

        setLayout(new java.awt.BorderLayout(8, 8));

        etiquetaFiltro.setText("Nombre o parte del nombre de la afección:");
        add(etiquetaFiltro, java.awt.BorderLayout.NORTH);
        add(campoFiltro, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField campoFiltro;
    private javax.swing.JLabel etiquetaFiltro;
    // End of variables declaration//GEN-END:variables
}
