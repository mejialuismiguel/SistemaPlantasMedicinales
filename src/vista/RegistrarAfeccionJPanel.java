package vista;

import java.util.List;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import modelo.catalogo.AfeccionFicha;
import modelo.catalogo.PlantaOpcion;

/**
 * Contenido del modal de alta de una afección. Mantiene aquí la captura visual;
 * la vista principal entrega las plantas y el controlador realiza el guardado.
 */
public class RegistrarAfeccionJPanel extends JPanel {
    /**
     * Crea el formulario. PLAGA se agrega primero para conservarlo como opción
     * inicial y la lista permite asociar más de una planta.
     */
    public RegistrarAfeccionJPanel() {
        initComponents();
        selectorTipo.addItem("PLAGA");
        selectorTipo.addItem("ENFERMEDAD");
        listaPlantas.setSelectionMode(
            ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    }

    /** Reemplaza las opciones de la lista por las plantas disponibles. */
    public void cargarPlantas(List<PlantaOpcion> plantas) {
        listaPlantas.setListData(plantas.toArray(PlantaOpcion[]::new));
        listaPlantas.setVisibleRowCount(
            Math.min(8, Math.max(3, plantas.size())));
    }

    /**
     * Convierte los controles en una ficha; las plantas se guardan como IDs,
     * no como los objetos usados para mostrarlas en la lista.
     */
    public AfeccionFicha crearFicha() {
        List<Integer> idsPlantas = listaPlantas.getSelectedValuesList().stream()
            .map(PlantaOpcion::id)
            .toList();
        return new AfeccionFicha(
            0, null, campoNombre.getText(),
            (String) selectorTipo.getSelectedItem(),
            campoSintomas.getText(), campoTratamiento.getText(), idsPlantas);
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        datos = new javax.swing.JPanel();
        etiquetaNombre = new javax.swing.JLabel();
        campoNombre = new javax.swing.JTextField();
        etiquetaTipo = new javax.swing.JLabel();
        selectorTipo = new javax.swing.JComboBox<>();
        etiquetaSintomas = new javax.swing.JLabel();
        campoSintomas = new javax.swing.JTextField();
        etiquetaTratamiento = new javax.swing.JLabel();
        campoTratamiento = new javax.swing.JTextField();
        panelPlantas = new javax.swing.JPanel();
        etiquetaPlantas = new javax.swing.JLabel();
        scrollPlantas = new javax.swing.JScrollPane();
        listaPlantas = new javax.swing.JList<>();

        setLayout(new java.awt.BorderLayout());

        datos.setLayout(new java.awt.GridLayout(4, 2, 8, 4));

        etiquetaNombre.setText("Nombre");
        datos.add(etiquetaNombre);
        campoNombre.setColumns(24);
        datos.add(campoNombre);

        etiquetaTipo.setText("Tipo");
        datos.add(etiquetaTipo);
        datos.add(selectorTipo);

        etiquetaSintomas.setText("Síntomas");
        datos.add(etiquetaSintomas);
        campoSintomas.setColumns(24);
        datos.add(campoSintomas);

        etiquetaTratamiento.setText("Tratamiento orgánico");
        datos.add(etiquetaTratamiento);
        campoTratamiento.setColumns(24);
        datos.add(campoTratamiento);
        add(datos, java.awt.BorderLayout.NORTH);

        panelPlantas.setLayout(new java.awt.BorderLayout());
        etiquetaPlantas.setText("Especies afectadas");
        panelPlantas.add(etiquetaPlantas, java.awt.BorderLayout.NORTH);

        scrollPlantas.setViewportView(listaPlantas);
        panelPlantas.add(scrollPlantas, java.awt.BorderLayout.CENTER);
        add(panelPlantas, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField campoNombre;
    private javax.swing.JTextField campoSintomas;
    private javax.swing.JTextField campoTratamiento;
    private javax.swing.JPanel datos;
    private javax.swing.JLabel etiquetaNombre;
    private javax.swing.JLabel etiquetaPlantas;
    private javax.swing.JLabel etiquetaSintomas;
    private javax.swing.JLabel etiquetaTipo;
    private javax.swing.JLabel etiquetaTratamiento;
    private javax.swing.JList<PlantaOpcion> listaPlantas;
    private javax.swing.JPanel panelPlantas;
    private javax.swing.JScrollPane scrollPlantas;
    private javax.swing.JComboBox<String> selectorTipo;
    // End of variables declaration//GEN-END:variables
}
