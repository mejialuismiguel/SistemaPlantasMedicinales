package vista;

import javax.swing.JPanel;

/**
 * Panel de credenciales presentado por Auth.login. Solo captura el usuario y
 * la contraseña; la consulta, los intentos y los bloqueos se manejan en Auth.
 */
public class InicioSesionJPanel extends JPanel {
    /** Crea el formulario de usuario y contraseña. */
    public InicioSesionJPanel() {
        initComponents();
    }

    /** Devuelve el usuario escrito; Auth aplica el recorte antes de consultar. */
    public String usuarioIngresado() {
        return campoUsuario.getText();
    }

    /**
     * Devuelve la contraseña como caracteres para evitar crear un String
     * inmutable antes de verificarla.
     */
    public char[] contrasenaIngresada() {
        return campoContrasena.getPassword();
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        etiquetaUsuario = new javax.swing.JLabel();
        campoUsuario = new javax.swing.JTextField();
        etiquetaContrasena = new javax.swing.JLabel();
        campoContrasena = new javax.swing.JPasswordField();

        setLayout(new java.awt.GridLayout(2, 2));

        etiquetaUsuario.setText("Usuario");
        add(etiquetaUsuario);
        campoUsuario.setColumns(18);
        add(campoUsuario);

        etiquetaContrasena.setText("Contraseña");
        add(etiquetaContrasena);
        campoContrasena.setColumns(18);
        add(campoContrasena);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPasswordField campoContrasena;
    private javax.swing.JTextField campoUsuario;
    private javax.swing.JLabel etiquetaContrasena;
    private javax.swing.JLabel etiquetaUsuario;
    // End of variables declaration//GEN-END:variables
}
