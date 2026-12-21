package vista;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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

    /**
     * Muestra primero el panel de lote y síntomas y después el selector de
     * imágenes. Cancelar cualquiera de los pasos devuelve empty y no envía
     * una solicitud parcial.
     */
    public Optional<RegistroSolicitudDiagnostico> solicitar(
            List<LoteFicha> lotes) {
        if (lotes.isEmpty()) {
            mostrarError("No hay lotes disponibles. Registre un lote antes "
                + "de solicitar un diagnóstico.");
            return Optional.empty();
        }

        DatosSolicitudDiagnosticoJPanel formulario =
            new DatosSolicitudDiagnosticoJPanel();
        formulario.cargarLotes(lotes);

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
        LoteFicha lote = formulario.loteSeleccionado();
        return Optional.of(new RegistroSolicitudDiagnostico(
            lote == null ? 0 : lote.id(),
            formulario.sintomasIngresados(),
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton enviar;
    private javax.swing.JTextArea instrucciones;
    private javax.swing.JScrollPane scrollInstrucciones;
    // End of variables declaration//GEN-END:variables
}
