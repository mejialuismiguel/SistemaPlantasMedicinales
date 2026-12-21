package vista;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteFicha;

/** Vista para consultar y registrar lotes de siembra. */
public class LotesJFrame extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID", "Código", "Lote", "Planta", "Siembra", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    /** Prepara la tabla y el botón de registro de lotes. */
    public LotesJFrame() {
        initComponents();
        tabla.setModel(modelo);
        tabla.setAutoCreateRowSorter(true);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Conecta el botón al controlador para separar vista y reglas de negocio. */
    public void setAccionRegistro(Runnable alRegistrar) {
        registrar.addActionListener(evento -> alRegistrar.run());
    }

    /** Refresca la tabla con los lotes recibidos del controlador. */
    public void mostrarLotes(List<LoteFicha> lotes) {
        modelo.setRowCount(0);
        for (LoteFicha lote : lotes) {
            modelo.addRow(new Object[]{
                lote.id(), lote.codigo(), lote.nombre(), lote.nombrePlanta(),
                lote.fechaSiembra(), lote.estado()
            });
        }
    }

    /** Recoge nombre, planta y fecha para solicitar el alta de un lote. */
    public Optional<LoteFicha> solicitarRegistro(List<PlantaOpcion> plantas) {
        JTextField nombre = new JTextField(24);
        JComboBox<PlantaOpcion> selectorPlanta = new JComboBox<>(
            plantas.toArray(PlantaOpcion[]::new));
        JTextField fechaSiembra = new JTextField(LocalDate.now().toString(), 12);

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 6, 4, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        agregarCampo(formulario, restricciones, 0, "Nombre del lote", nombre);
        agregarCampo(formulario, restricciones, 1, "Planta", selectorPlanta);
        agregarCampo(formulario, restricciones, 2,
            "Fecha de siembra (YYYY-MM-DD)", fechaSiembra);

        int respuesta = JOptionPane.showConfirmDialog(
            this, formulario, "Registrar lote", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }

        PlantaOpcion planta = (PlantaOpcion) selectorPlanta.getSelectedItem();
        if (planta == null) {
            return Optional.of(new LoteFicha(
                0, null, nombre.getText(), 0, null, fechaSiembra.getText(), null));
        }
        return Optional.of(new LoteFicha(
            0, null, nombre.getText(), planta.id(), planta.nombreComun(),
            fechaSiembra.getText(), "ACTIVO"));
    }

    /** Muestra el resultado de una operación de lotes. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Informa errores en el contexto de los lotes de siembra. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Lotes de siembra", JOptionPane.ERROR_MESSAGE);
    }

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();
        scrollTabla = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        botones = new javax.swing.JPanel();
        registrar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        titulo.setText("Mis lotes de siembra");
        add(titulo, java.awt.BorderLayout.NORTH);

        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        registrar.setText("Registrar lote (CU-05)");
        botones.add(registrar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    /** Mantiene alineados los nombres de campo y sus controles. */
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
