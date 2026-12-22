package vista;

import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import java.util.Objects;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Diálogo común con sus mensajes, botones y distribución declarados en un formulario. */
public final class DialogoPersonalizado extends JDialog {
    private enum Resultado {
        ACEPTAR, CANCELAR, SI, NO
    }

    private Resultado resultado = Resultado.CANCELAR;
    private Resultado resultadoAceptar = Resultado.ACEPTAR;
    private Resultado resultadoCancelar = Resultado.CANCELAR;
    public DialogoPersonalizado() {
        this(null);
    }

    private DialogoPersonalizado(Window propietario) {
        super(propietario, Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
    }

    /** Presenta un formulario con botones Aceptar y Cancelar. */
    public static boolean confirmarFormulario(
            Component padre, String titulo, JPanel formulario) {
        Objects.requireNonNull(formulario, "formulario");
        return mostrarFormulario(padre, titulo, formulario)
            == Resultado.ACEPTAR;
    }

    /** Presenta un panel de resultados con un botón para cerrar. */
    public static void mostrarPanel(
            Component padre, String titulo, JPanel panel) {
        Objects.requireNonNull(panel, "panel");
            mostrarFormulario(padre, titulo, panel);
    }

    /** Presenta una pregunta con botones Sí y No. */
    public static boolean confirmarSiNo(
            Component padre, String titulo, String texto) {
        DialogoPersonalizado contenido = crear(padre);
        contenido.mensaje.setText(texto);
        contenido.configurarBotones(true, false);
        return contenido.mostrar(padre, titulo) == Resultado.SI;
    }

    /** Presenta un mensaje informativo con un botón para cerrar. */
    public static void mostrarMensaje(
            Component padre, String titulo, String texto) {
        DialogoPersonalizado contenido = crear(padre);
        contenido.mensaje.setText(texto);
        contenido.configurarBotones(false, false);
        contenido.mostrar(padre, titulo);
    }

    /** Presenta un error con un botón para cerrar. */
    public static void mostrarError(
            Component padre, String titulo, String texto) {
        mostrarMensaje(padre, titulo, texto);
    }

    private static Resultado mostrarFormulario(
            Component padre, String titulo, JPanel formulario) {
        if (!(formulario instanceof FormularioModal formularioModal)) {
            throw new IllegalArgumentException(
                "El formulario debe declarar sus botones modales");
        }
        DialogoPersonalizado contenido = crear(padre);
        contenido.scrollMensaje.setVisible(false);
        contenido.panelContenido.add(formulario, java.awt.BorderLayout.CENTER);
        contenido.botones.setVisible(false);
        formularioModal.conectarAcciones(
            () -> contenido.terminar(Resultado.ACEPTAR),
            () -> contenido.terminar(Resultado.CANCELAR));
        return contenido.mostrar(padre, titulo);
    }

    private static DialogoPersonalizado crear(Component padre) {
        Window propietario = padre == null
            ? null : SwingUtilities.getWindowAncestor(padre);
        return new DialogoPersonalizado(propietario);
    }

    private void configurarBotones(boolean preguntaSiNo, boolean conCancelar) {
        aceptar.setText(preguntaSiNo ? "Sí" : "Aceptar");
        cancelar.setText(preguntaSiNo ? "No" : "Cancelar");
        cancelar.setVisible(preguntaSiNo || conCancelar);
        resultadoAceptar = preguntaSiNo ? Resultado.SI : Resultado.ACEPTAR;
        resultadoCancelar = preguntaSiNo ? Resultado.NO : Resultado.CANCELAR;
    }

    private Resultado mostrar(Component padre, String titulo) {
        setTitle(titulo);
        if (botones.isVisible()) {
            getRootPane().setDefaultButton(aceptar);
        }
        pack();
        setLocationRelativeTo(padre);
        setVisible(true);
        return resultado;
    }

    private void terminar(Resultado valor) {
        resultado = valor;
        dispose();
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollMensaje = new javax.swing.JScrollPane();
        mensaje = new javax.swing.JTextArea();
        panelContenido = new javax.swing.JPanel();
        botones = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout(8, 8));

        mensaje.setEditable(false);
        mensaje.setColumns(40);
        mensaje.setLineWrap(true);
        mensaje.setRows(4);
        mensaje.setWrapStyleWord(true);
        scrollMensaje.setViewportView(mensaje);
        getContentPane().add(scrollMensaje, java.awt.BorderLayout.NORTH);

        panelContenido.setLayout(new java.awt.BorderLayout());
        getContentPane().add(panelContenido, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        aceptar.setText("Aceptar");
        aceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                aceptarActionPerformed(evento);
            }
        });
        botones.add(aceptar);
        cancelar.setText("Cancelar");
        cancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                cancelarActionPerformed(evento);
            }
        });
        botones.add(cancelar);
        getContentPane().add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void aceptarActionPerformed(java.awt.event.ActionEvent evento) {
        terminar(resultadoAceptar);
    }

    private void cancelarActionPerformed(java.awt.event.ActionEvent evento) {
        terminar(resultadoCancelar);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botones;
    private javax.swing.JButton cancelar;
    private javax.swing.JTextArea mensaje;
    private javax.swing.JPanel panelContenido;
    private javax.swing.JScrollPane scrollMensaje;
    // End of variables declaration//GEN-END:variables
}
