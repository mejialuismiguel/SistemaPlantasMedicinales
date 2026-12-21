package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.cultivo.AvanceFicha;
import modelo.cultivo.EtapaOpcion;
import modelo.cultivo.LoteFicha;
import modelo.cultivo.RegistroAvance;

/** Vista para consultar y registrar avances de crecimiento. */
public class AvancesJFrame extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID", "Lote", "Fecha", "Altura cm", "Etapa"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    private final JTable tabla = new JTable(modelo);
    private final JLabel titulo = new JLabel("Avances de crecimiento");
    private final JScrollPane scrollTabla = new JScrollPane(tabla);
    private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JButton registrar = new JButton("Registrar avance (CU-06)");

    /** Prepara la tabla, etiquetas y controles del formulario. */
    public AvancesJFrame() {
        initComponents();
    }

    /** Permite que el controlador procese el clic sin poner reglas aquí. */
    public void setAccionRegistro(Runnable alRegistrar) {
        registrar.addActionListener(evento -> alRegistrar.run());
    }

    /** Reemplaza el contenido de la tabla con los avances recibidos. */
    public void mostrarAvances(List<AvanceFicha> avances) {
        modelo.setRowCount(0);
        for (AvanceFicha avance : avances) {
            modelo.addRow(new Object[]{
                avance.id(), avance.nombreLote(), avance.fechaObservacion(),
                avance.alturaPromedio(), avance.nombreEtapa()
            });
        }
    }

    /** Recoge los datos del avance y los devuelve al controlador para validarlos. */
    public Optional<RegistroAvance> solicitarRegistro(List<LoteFicha> lotes,
            List<EtapaOpcion> etapas) {
        JTextField fecha = new JTextField(LocalDate.now().toString(), 12);
        JTextField altura = new JTextField(12);
        JComboBox<LoteFicha> selectorLote = new JComboBox<>(
            lotes.toArray(LoteFicha[]::new));
        JComboBox<EtapaOpcion> selectorEtapa = new JComboBox<>(
            etapas.toArray(EtapaOpcion[]::new));

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 6, 4, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        agregarCampo(formulario, restricciones, 0, "Lote", selectorLote);
        agregarCampo(formulario, restricciones, 1,
            "Fecha de observación (YYYY-MM-DD)", fecha);
        agregarCampo(formulario, restricciones, 2, "Altura promedio (cm)", altura);
        agregarCampo(formulario, restricciones, 3, "Etapa fenológica", selectorEtapa);

        int respuesta = JOptionPane.showConfirmDialog(
            this, formulario, "Registrar avance", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }

        Path fotografia = elegirFotografia();
        if (fotografia == null && JOptionPane.showConfirmDialog(
                this, "¿Guardar el avance sin fotografía?",
                "Sin fotografía", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return Optional.empty();
        }

        LoteFicha lote = (LoteFicha) selectorLote.getSelectedItem();
        EtapaOpcion etapa = (EtapaOpcion) selectorEtapa.getSelectedItem();
        if (lote == null || etapa == null) {
            return Optional.of(new RegistroAvance(
                0, fecha.getText(), altura.getText(), 0, fotografia));
        }
        return Optional.of(new RegistroAvance(
            lote.id(), fecha.getText(), altura.getText(), etapa.id(), fotografia));
    }

    /** Muestra una confirmación después de una operación correcta. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Presenta errores de registro con el contexto de esta pantalla. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Avances de crecimiento", JOptionPane.ERROR_MESSAGE);
    }

    /** Organiza la pantalla principal y desactiva la edición directa de la tabla. */
    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabla.setAutoCreateRowSorter(true);
        add(titulo, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        botones.add(registrar);
        add(botones, BorderLayout.SOUTH);
    }

    /** Abre el selector de archivos para adjuntar una foto opcional al avance. */
    private Path elegirFotografia() {
        JFileChooser selector = new JFileChooser();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return selector.getSelectedFile().toPath();
    }

    /** Alinea una etiqueta y su control para mantener el formulario legible. */
    private void agregarCampo(JPanel panel, GridBagConstraints restricciones,
            int fila, String etiqueta, java.awt.Component campo) {
        restricciones.gridy = fila;
        restricciones.gridx = 0;
        restricciones.weightx = 0;
        panel.add(new JLabel(etiqueta), restricciones);
        restricciones.gridx = 1;
        restricciones.weightx = 1;
        panel.add(campo, restricciones);
    }
}
