package vista;

/** Formulario base editable desde NetBeans GUI Builder. */
public class DiagnosticosJFrame extends javax.swing.JFrame {
    public DiagnosticosJFrame() {
        initComponents();
        setTitle("Diagnósticos");
        setSize(640, 420);
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        titulo.setText("Diagnósticos");
        getContentPane().add(titulo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
