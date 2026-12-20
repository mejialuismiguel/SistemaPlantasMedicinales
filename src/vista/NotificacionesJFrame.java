package vista;

/** Formulario base editable desde NetBeans GUI Builder. */
public class NotificacionesJFrame extends javax.swing.JFrame {
    public NotificacionesJFrame() {
        initComponents();
        setTitle("Notificaciones");
        setSize(640, 420);
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        titulo.setText("Notificaciones");
        getContentPane().add(titulo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
