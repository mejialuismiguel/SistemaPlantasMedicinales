package vista;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import modelo.cultivo.LoteFicha;
import modelo.diagnostico.RegistroSolicitudDiagnostico;

/** Vista para que el agricultor solicite un diagnóstico. */
public class SolicitarDiagnosticoJFrame extends JPanel {
    /** Prepara las instrucciones y el botón para iniciar una solicitud. */
    public SolicitarDiagnosticoJFrame() {
        initComponents();
        instrucciones.setEditable(false);
        instrucciones.setLineWrap(true);
        instrucciones.setWrapStyleWord(true);
        instrucciones.setText(
            "Seleccione uno de sus lotes, describa los síntomas y adjunte "
            + "entre 1 y 5 fotografías JPG, JPEG o PNG (máximo 5 MB cada una).");
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Deja que el controlador procese el envío sin poner reglas de negocio aquí. */
    public void setAccionEnviar(Runnable accion) {
        enviar.addActionListener(evento -> accion.run());
    }

    /** Recoge lote, síntomas e imágenes y devuelve los datos al controlador. */
    public Optional<RegistroSolicitudDiagnostico> solicitar(
            List<LoteFicha> lotes) {
        if (lotes.isEmpty()) {
            mostrarError("No hay lotes disponibles. Registre un lote antes "
                + "de solicitar un diagnóstico.");
            return Optional.empty();
        }

        JComboBox<LoteFicha> selectorLote = new JComboBox<>(
            lotes.toArray(LoteFicha[]::new));
        JTextArea sintomas = new JTextArea(6, 32);
        sintomas.setLineWrap(true);
        sintomas.setWrapStyleWord(true);

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(5, 6, 5, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        agregarCampo(formulario, restricciones, 0, "Lote", selectorLote);
        restricciones.gridy = 1;
        restricciones.gridx = 0;
        restricciones.weightx = 0;
        formulario.add(new JLabel("Síntomas observados"), restricciones);
        restricciones.gridx = 1;
        restricciones.weightx = 1;
        restricciones.weighty = 1;
        restricciones.fill = GridBagConstraints.BOTH;
        formulario.add(new JScrollPane(sintomas), restricciones);
        restricciones.gridy = 2;
        restricciones.gridx = 1;
        restricciones.weighty = 0;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(new JLabel("Ingrese entre 10 y 500 caracteres."),
            restricciones);
        restricciones.gridy = 3;
        formulario.add(new JLabel(
            "En el siguiente paso adjunte de 1 a 5 imágenes JPG, JPEG o PNG "
            + "de hasta 5 MB cada una."), restricciones);

        int respuesta = JOptionPane.showConfirmDialog(
            this, formulario, "Nueva solicitud de diagnóstico",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }

        JFileChooser selectorFotografias = new JFileChooser();
        selectorFotografias.setDialogTitle(
            "Seleccione de 1 a 5 fotografías");
        selectorFotografias.setAcceptAllFileFilterUsed(false);
        selectorFotografias.setFileFilter(new FileNameExtensionFilter(
            "Imágenes JPG, JPEG y PNG", "jpg", "jpeg", "png"));
        selectorFotografias.setMultiSelectionEnabled(true);
        if (selectorFotografias.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return Optional.empty();
        }
        List<Path> fotografias = Arrays.stream(
                selectorFotografias.getSelectedFiles())
            .map(archivo -> archivo.toPath())
            .toList();
        if (fotografias.isEmpty() || fotografias.size() > 5) {
            mostrarError("Seleccione entre 1 y 5 fotografías");
            return Optional.empty();
        }
        LoteFicha lote = (LoteFicha) selectorLote.getSelectedItem();
        return Optional.of(new RegistroSolicitudDiagnostico(
            lote == null ? 0 : lote.id(),
            sintomas.getText(),
            fotografias));
    }

    /** Informa que la solicitud se completó correctamente. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Muestra errores del flujo de solicitud en su contexto. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Solicitar diagnóstico", JOptionPane.ERROR_MESSAGE);
    }

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollInstrucciones = new javax.swing.JScrollPane();
        instrucciones = new javax.swing.JTextArea();
        botones = new javax.swing.JPanel();
        enviar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        scrollInstrucciones.setViewportView(instrucciones);
        add(scrollInstrucciones, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        enviar.setText("Enviar solicitud (CU-09)");
        botones.add(enviar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    /** Alinea la etiqueta de un campo con su selector o área de texto. */
    private void agregarCampo(JPanel panel, GridBagConstraints restricciones,
            int fila, String etiqueta, java.awt.Component campo) {
        restricciones.gridy = fila;
        restricciones.gridx = 0;
        restricciones.weightx = 0;
        restricciones.weighty = 0;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        panel.add(new JLabel(etiqueta), restricciones);
        restricciones.gridx = 1;
        restricciones.weightx = 1;
        panel.add(campo, restricciones);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton enviar;
    private javax.swing.JTextArea instrucciones;
    private javax.swing.JScrollPane scrollInstrucciones;
    // End of variables declaration//GEN-END:variables
}
