package vista;

import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.PlantaFicha;

/** Vista del catálogo de plantas; no contiene acceso a datos ni reglas de negocio. */
public class PlantasJFrame extends JPanel {
    private final DefaultTableModel modelo;
    /** Prepara la tabla y las acciones del catálogo de plantas. */
    public PlantasJFrame() {
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Conecta registrar y modificar con las operaciones del controlador. */
    public void setAcciones(Runnable alRegistrar, IntConsumer alModificar) {
        registrar.addActionListener(evento -> alRegistrar.run());
        modificar.addActionListener(evento -> {
            Integer id = idSeleccionado();
            if (id == null) {
                mostrarError("Seleccione una planta");
                return;
            }
            alModificar.accept(id);
        });
    }

    /** Devuelve el ID seleccionado aunque el usuario haya ordenado la tabla. */
    public Integer idSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return ((Number) modelo.getValueAt(filaModelo, 0)).intValue();
    }

    /** Actualiza las filas del catálogo sin permitir editarlas directamente. */
    public void mostrarPlantas(List<PlantaFicha> plantas) {
        modelo.setRowCount(0);
        for (PlantaFicha planta : plantas) {
            modelo.addRow(new Object[]{
                planta.id(), planta.codigo(), planta.nombreComun(),
                planta.nombreCientifico()
            });
        }
    }

    /**
     * Abre el mismo panel para un alta (actual null) o una edición (actual
     * presente). Cancelar devuelve empty; las reglas de negocio quedan en el
     * servicio, no en el formulario.
     */
    public Optional<PlantaFicha> solicitarFicha(PlantaFicha actual) {
        RegistrarPlantaJPanel formulario = new RegistrarPlantaJPanel();
        formulario.configurar(actual);

        String titulo = actual == null ? "Registrar planta" : "Modificar planta";
        int respuesta = JOptionPane.showConfirmDialog(
            this, formulario, titulo, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }

        return Optional.of(formulario.crearFicha(actual));
    }

    /** Confirma si se debe abrir una ficha existente con nombre repetido. */
    public boolean confirmarEdicionDuplicada() {
        return JOptionPane.showConfirmDialog(
            this,
            "Planta existente. ¿Modificar la ficha existente?",
            "Nombre científico duplicado",
            JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }

    /** Confirma una operación completada correctamente. */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    /** Muestra errores del catálogo con un título reconocible. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Catálogo de plantas", JOptionPane.ERROR_MESSAGE);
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
        modificar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        titulo.setText("Catálogo de plantas medicinales");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Código", "Común", "Científico"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tabla.setAutoCreateRowSorter(true);
        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        registrar.setText("Registrar ficha (CU-01)");
        botones.add(registrar);
        modificar.setText("Modificar ficha (CU-02)");
        botones.add(modificar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton modificar;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
