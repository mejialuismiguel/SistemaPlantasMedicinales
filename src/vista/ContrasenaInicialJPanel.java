package vista;

import javax.swing.JPanel;

/**
 * Panel usado por Auth.seed para capturar la contraseña de un rol durante
 * la configuración inicial; no almacena ni valida la contraseña por sí mismo.
 */
public class ContrasenaInicialJPanel extends JPanel implements FormularioModal {
    private Runnable accionAceptar = () -> {};
    private Runnable accionCancelar = () -> {};

    /** Crea el campo protegido que recibe la contraseña. */
    public ContrasenaInicialJPanel() {
        initComponents();
    }

    @Override
    public void conectarAcciones(Runnable aceptar, Runnable cancelar) {
        accionAceptar = aceptar;
        accionCancelar = cancelar;
    }

    /**
     * Devuelve la contraseña como caracteres. Auth.seed comprueba su longitud
     * y luego la transforma en un hash antes de guardarla.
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
        etiquetaContrasena = new javax.swing.JLabel();
        campoContrasena = new javax.swing.JPasswordField();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        etiquetaContrasena.setText("Contraseña");
        add(etiquetaContrasena, java.awt.BorderLayout.WEST);

        campoContrasena.setColumns(20);
        add(campoContrasena, java.awt.BorderLayout.CENTER);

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
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JLabel etiquetaContrasena;
    // End of variables declaration//GEN-END:variables
}
