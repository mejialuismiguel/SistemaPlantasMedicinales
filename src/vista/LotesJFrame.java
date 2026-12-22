package vista;

import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteFicha;

/** Vista para consultar y registrar lotes de siembra. */
public class LotesJFrame extends JPanel {
    private final DefaultTableModel modelo;
    /** Prepara la tabla y el botón de registro de lotes. */
    public LotesJFrame() {
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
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

    /**
     * Abre el panel de captura como modal, carga las plantas y transforma
     * los datos aceptados en una ficha. Si se cancela, devuelve empty.
     */
    public Optional<LoteFicha> solicitarRegistro(List<PlantaOpcion> plantas) {
        RegistrarLoteJPanel formulario = new RegistrarLoteJPanel();
        formulario.cargarPlantas(plantas);

        int respuesta = JOptionPane.showConfirmDialog(
            this, formulario, "Registrar lote", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }

        PlantaOpcion planta = formulario.plantaSeleccionada();
        if (planta == null) {
            return Optional.of(new LoteFicha(
                0, null, formulario.nombreIngresado(), 0, null,
                formulario.fechaIngresada(), null));
        }
        return Optional.of(new LoteFicha(
            0, null, formulario.nombreIngresado(), planta.id(),
            planta.nombreComun(), formulario.fechaIngresada(), "ACTIVO"));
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

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Código", "Lote", "Planta", "Siembra", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tabla.setAutoCreateRowSorter(true);
        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        registrar.setText("Registrar lote (CU-05)");
        botones.add(registrar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
