package vista;

import java.util.List;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.AfeccionFicha;

/** Vista para presentar coincidencias del catálogo en una tabla diseñada. */
public class ResultadosAfeccionesJPanel extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"Código", "Nombre", "Tipo", "Síntomas", "Tratamiento"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    /** Crea la tabla declarada en el formulario visual. */
    public ResultadosAfeccionesJPanel() {
        initComponents();
        tablaResultados.setModel(modelo);
        tablaResultados.setAutoCreateRowSorter(true);
        tablaResultados.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    }

    /** Actualiza las filas con los resultados obtenidos por el servicio. */
    public void cargarResultados(List<AfeccionFicha> afecciones) {
        modelo.setRowCount(0);
        for (AfeccionFicha afeccion : afecciones) {
            modelo.addRow(new Object[]{
                afeccion.codigo(), afeccion.nombre(), afeccion.tipo(),
                afeccion.sintomas(), afeccion.tratamiento()
            });
        }
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollResultados = new javax.swing.JScrollPane();
        tablaResultados = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        scrollResultados.setViewportView(tablaResultados);
        add(scrollResultados, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane scrollResultados;
    private javax.swing.JTable tablaResultados;
    // End of variables declaration//GEN-END:variables
}
