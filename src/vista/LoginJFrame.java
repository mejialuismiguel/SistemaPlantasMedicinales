package vista;

/**
 * Plantilla gráfica generada por NetBeans; no participa en el inicio de sesión
 * activo, que actualmente se gestiona desde {@code plantas.Main}.
 */
public class LoginJFrame extends javax.swing.JFrame {
    /** Crea la plantilla vacía de inicio de sesión. */
    public LoginJFrame() {
        initComponents();
        setTitle("Inicio de sesión");
        setSize(640, 420);
        setLocationRelativeTo(null);
    }

    /** Construye los componentes definidos por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        titulo.setText("Inicio de sesión");
        getContentPane().add(titulo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
