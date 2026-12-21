package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.AfeccionFicha;
import modelo.catalogo.PlantaOpcion;

/** Vista del catálogo de plagas y enfermedades. */
public class PlagasJFrame extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID", "Código", "Nombre", "Tipo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    private final JTable tabla = new JTable(modelo);
    private final JLabel titulo = new JLabel("Catálogo de plagas y enfermedades");
    private final JScrollPane scrollTabla = new JScrollPane(tabla);
    private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JButton registrar =
        new JButton("Registrar plaga/enfermedad (CU-03)");
    private final JButton consultar = new JButton("Consultar catálogo (CU-04)");

    /** Prepara la pantalla del catálogo de plagas y enfermedades. */
    public PlagasJFrame() {
        initComponents();
    }

    /** Entrega al controlador las acciones que inicia el usuario. */
    public void setAcciones(Runnable alRegistrar, Runnable alConsultar) {
        registrar.addActionListener(evento -> alRegistrar.run());
        consultar.addActionListener(evento -> alConsultar.run());
    }

    /** Reemplaza la lista visible con las afecciones del catálogo. */
    public void mostrarAfecciones(List<AfeccionFicha> afecciones) {
        modelo.setRowCount(0);
        for (AfeccionFicha afeccion : afecciones) {
            modelo.addRow(new Object[]{
                afeccion.id(), afeccion.codigo(), afeccion.nombre(), afeccion.tipo()
            });
        }
    }

    /** Recoge datos y plantas asociadas para registrar una afección. */
    public Optional<AfeccionFicha> solicitarRegistro(List<PlantaOpcion> plantas) {
        JTextField nombre = new JTextField(24);
        JComboBox<String> tipo = new JComboBox<>(
            new String[]{"PLAGA", "ENFERMEDAD"});
        JTextField sintomas = new JTextField(24);
        JTextField tratamiento = new JTextField(24);
        JList<PlantaOpcion> listaPlantas = new JList<>(
            plantas.toArray(PlantaOpcion[]::new));
        listaPlantas.setSelectionMode(
            ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listaPlantas.setVisibleRowCount(Math.min(8, Math.max(3, plantas.size())));

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 6, 4, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.fill = GridBagConstraints.HORIZONTAL;

        agregarCampo(formulario, restricciones, 0, "Nombre", nombre);
        agregarCampo(formulario, restricciones, 1, "Tipo", tipo);
        agregarCampo(formulario, restricciones, 2, "Síntomas", sintomas);
        agregarCampo(formulario, restricciones, 3, "Tratamiento orgánico", tratamiento);

        restricciones.gridx = 0;
        restricciones.gridy = 4;
        restricciones.weightx = 0;
        formulario.add(new JLabel("Especies afectadas"), restricciones);
        restricciones.gridx = 1;
        restricciones.weightx = 1;
        restricciones.weighty = 1;
        restricciones.fill = GridBagConstraints.BOTH;
        formulario.add(new JScrollPane(listaPlantas), restricciones);

        int respuesta = JOptionPane.showConfirmDialog(
            this, formulario, "Registrar plaga o enfermedad",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }

        List<Integer> idsPlantas = listaPlantas.getSelectedValuesList().stream()
            .map(PlantaOpcion::id)
            .toList();
        return Optional.of(new AfeccionFicha(
            0, null, nombre.getText(), (String) tipo.getSelectedItem(),
            sintomas.getText(), tratamiento.getText(), idsPlantas));
    }

    /** Solicita el texto con el que el servicio buscará afecciones. */
    public Optional<String> solicitarFiltro() {
        String filtro = JOptionPane.showInputDialog(
            this, "Nombre o parte del nombre de la afección");
        return filtro == null ? Optional.empty() : Optional.of(filtro.trim());
    }

    /** Presenta en una tabla las coincidencias de la búsqueda. */
    public void mostrarResultados(List<AfeccionFicha> afecciones) {
        if (afecciones.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sin resultados");
            return;
        }
        DefaultTableModel resultados = new DefaultTableModel(
            new Object[]{"Código", "Nombre", "Tipo", "Síntomas", "Tratamiento"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
        for (AfeccionFicha afeccion : afecciones) {
            resultados.addRow(new Object[]{
                afeccion.codigo(), afeccion.nombre(), afeccion.tipo(),
                afeccion.sintomas(), afeccion.tratamiento()
            });
        }
        JTable tablaResultados = new JTable(resultados);
        tablaResultados.setAutoCreateRowSorter(true);
        tablaResultados.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JOptionPane.showMessageDialog(
            this, new JScrollPane(tablaResultados), "Resultados del catálogo",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /** Confirma una operación terminada correctamente. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Muestra un error dentro del contexto del catálogo de afecciones. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Catálogo de afecciones", JOptionPane.ERROR_MESSAGE);
    }

    /** Distribuye el título, la tabla y los botones de catálogo. */
    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabla.setAutoCreateRowSorter(true);
        add(titulo, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        botones.add(registrar);
        botones.add(consultar);
        add(botones, BorderLayout.SOUTH);
    }

    /** Alinea etiquetas y controles en los formularios de este panel. */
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
}
