package vista;

import java.util.List;
import javax.swing.JDialog;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.AfeccionFicha;

/** Vista para presentar coincidencias del catálogo en una tabla diseñada. */
public class ResultadosAfeccionesJDialog extends JDialog {
    private final DefaultTableModel modelo;

    /** Crea la tabla declarada en el formulario visual. */
    public ResultadosAfeccionesJDialog(java.awt.Component parent) {
        super(parent == null ? null
                : javax.swing.SwingUtilities.getWindowAncestor(parent),
            java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
        modelo = (DefaultTableModel) tablaResultados.getModel();
    }


    /** Actualiza las filas con los resultados de la consulta. */
    public void cargarResultados(List<AfeccionFicha> afecciones) {
        modelo.setRowCount(0);
        for (AfeccionFicha afeccion : afecciones) {
            modelo.addRow(new Object[]{
                afeccion.codigo(), afeccion.nombre(), afeccion.tipo(),
                afeccion.sintomas(), afeccion.tratamiento()
            });
        }
    }

    private void cerrarActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_cerrarActionPerformed
        dispose();
    }//GEN-LAST:event_cerrarActionPerformed

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollResultados = new javax.swing.JScrollPane();
        tablaResultados = new javax.swing.JTable();
        botonesFormulario = new javax.swing.JPanel();
        cerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        tablaResultados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Código", "Nombre", "Tipo", "Síntomas", "Tratamiento"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tablaResultados.setAutoCreateRowSorter(true);
        tablaResultados.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        scrollResultados.setViewportView(tablaResultados);
        getContentPane().add(scrollResultados, java.awt.BorderLayout.CENTER);

        botonesFormulario.setLayout(
            new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        cerrar.setText("Cerrar");
        cerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                cerrarActionPerformed(evento);
            }
        });
        botonesFormulario.add(cerrar);
        getContentPane().add(botonesFormulario, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane scrollResultados;
    private javax.swing.JTable tablaResultados;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cerrar;
    // End of variables declaration//GEN-END:variables
}
