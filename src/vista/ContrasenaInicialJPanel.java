package vista;

import javax.swing.JPanel;

/**
 * Panel usado por Auth.seed para capturar la contraseña de un rol durante
 * la configuración inicial; no almacena ni valida la contraseña por sí mismo.
 */
public class ContrasenaInicialJPanel extends JPanel {
    /** Crea el campo protegido que recibe la contraseña. */
    public ContrasenaInicialJPanel() {
        initComponents();
    }

    /**
     * Devuelve la contraseña como caracteres. Auth.seed comprueba su longitud
     * y luego la transforma en un hash antes de guardarla.
     */
    public char[] contrasenaIngresada() {
        return campoContrasena.getPassword();
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        etiquetaContrasena = new javax.swing.JLabel();
        campoContrasena = new javax.swing.JPasswordField();

        setLayout(new java.awt.BorderLayout());

        etiquetaContrasena.setText("Contraseña");
        add(etiquetaContrasena, java.awt.BorderLayout.WEST);

        campoContrasena.setColumns(20);
        add(campoContrasena, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPasswordField campoContrasena;
    private javax.swing.JLabel etiquetaContrasena;
    // End of variables declaration//GEN-END:variables
}
