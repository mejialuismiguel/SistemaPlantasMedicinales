package vista;

import java.util.List;
import javax.swing.JPanel;
import modelo.catalogo.AfeccionFicha;
import modelo.catalogo.PlantaOpcion;

/**
 * Contenido del modal de alta de una afección. Mantiene aquí la captura visual;
 * la vista principal carga las plantas y guarda la afección al confirmar.
 */
public class RegistrarAfeccionJPanel extends JPanel implements FormularioModal {
    private Runnable accionAceptar = () -> {};
    private Runnable accionCancelar = () -> {};

    /** Crea el formulario; la lista permite asociar más de una planta. */
    public RegistrarAfeccionJPanel() {
        initComponents();
    }

    @Override
    public void conectarAcciones(Runnable aceptar, Runnable cancelar) {
        accionAceptar = aceptar;
        accionCancelar = cancelar;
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

    private void aceptarActionPerformed(java.awt.event.ActionEvent evento) {
        accionAceptar.run();
    }

    private void cancelarActionPerformed(java.awt.event.ActionEvent evento) {
        accionCancelar.run();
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
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        datos.setLayout(new java.awt.GridLayout(4, 2, 8, 4));

        etiquetaNombre.setText("Nombre");
        datos.add(etiquetaNombre);
        campoNombre.setColumns(24);
        datos.add(campoNombre);

        etiquetaTipo.setText("Tipo");
        selectorTipo.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[] {"PLAGA", "ENFERMEDAD"}));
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

        listaPlantas.setSelectionMode(
            javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        scrollPlantas.setViewportView(listaPlantas);
        panelPlantas.add(scrollPlantas, java.awt.BorderLayout.CENTER);
        add(panelPlantas, java.awt.BorderLayout.CENTER);

        botonesFormulario.setLayout(
            new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        aceptar.setText("Aceptar");
        aceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                aceptarActionPerformed(evento);
            }
        });
        botonesFormulario.add(aceptar);
        cancelar.setText("Cancelar");
        cancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                cancelarActionPerformed(evento);
            }
        });
        botonesFormulario.add(cancelar);
        add(botonesFormulario, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField campoNombre;
    private javax.swing.JTextField campoSintomas;
    private javax.swing.JTextField campoTratamiento;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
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
