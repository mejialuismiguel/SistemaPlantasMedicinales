package vista;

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
    /** Prepara la pantalla del catálogo de plagas y enfermedades. */
    public PlagasJFrame() {
        initComponents();
        tabla.setModel(modelo);
        tabla.setAutoCreateRowSorter(true);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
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

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();
        scrollTabla = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        botones = new javax.swing.JPanel();
        registrar = new javax.swing.JButton();
        consultar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        titulo.setText("Catálogo de plagas y enfermedades");
        add(titulo, java.awt.BorderLayout.NORTH);

        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        registrar.setText("Registrar plaga/enfermedad (CU-03)");
        botones.add(registrar);
        consultar.setText("Consultar catálogo (CU-04)");
        botones.add(consultar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton consultar;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
