package vista;

import javax.swing.JPanel;

/**
 * Panel de credenciales presentado por Auth.login. Solo captura el usuario y
 * la contraseña; la consulta, los intentos y los bloqueos se manejan en Auth.
 */
public class InicioSesionJPanel extends JPanel implements FormularioModal {
    private Runnable accionAceptar = () -> {};
    private Runnable accionCancelar = () -> {};

    /** Crea el formulario de usuario y contraseña. */
    public InicioSesionJPanel() {
        initComponents();
    }

    @Override
    public void conectarAcciones(Runnable aceptar, Runnable cancelar) {
        accionAceptar = aceptar;
        accionCancelar = cancelar;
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

    private void aceptarActionPerformed(java.awt.event.ActionEvent evento) {
        accionAceptar.run();
    }

    private void cancelarActionPerformed(java.awt.event.ActionEvent evento) {
        accionCancelar.run();
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        etiquetaUsuario = new javax.swing.JLabel();
        campoUsuario = new javax.swing.JTextField();
        etiquetaContrasena = new javax.swing.JLabel();
        campoContrasena = new javax.swing.JPasswordField();
        datosAcceso = new javax.swing.JPanel();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        datosAcceso.setLayout(new java.awt.GridLayout(2, 2));

        etiquetaUsuario.setText("Usuario");
        datosAcceso.add(etiquetaUsuario);
        campoUsuario.setColumns(18);
        datosAcceso.add(campoUsuario);

        etiquetaContrasena.setText("Contraseña");
        datosAcceso.add(etiquetaContrasena);
        campoContrasena.setColumns(18);
        datosAcceso.add(campoContrasena);
        add(datosAcceso, java.awt.BorderLayout.CENTER);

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
        add(botonesFormulario, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPasswordField campoContrasena;
    private javax.swing.JTextField campoUsuario;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JPanel datosAcceso;
    private javax.swing.JLabel etiquetaContrasena;
    private javax.swing.JLabel etiquetaUsuario;
    // End of variables declaration//GEN-END:variables
}
