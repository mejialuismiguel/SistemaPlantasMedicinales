package vista;

import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteEstadoOpcion;

/** Vista para consultar los cuidados de una planta y la etapa de un lote. */
public class GuiasJFrame extends JPanel {
    /** Construye la pantalla de consulta de recomendaciones de cultivo. */
    public GuiasJFrame() {
        initComponents();
        contenido.setEditable(false);
        contenido.setLineWrap(true);
        contenido.setWrapStyleWord(true);
        contenido.setText("Seleccione una planta para consultar sus cuidados.");
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Permite que el controlador reaccione a cambios de planta y consultas. */
    public void setAcciones(IntConsumer alSeleccionarPlanta, Runnable alConsultar) {
        selectorPlanta.addActionListener(evento -> {
            PlantaOpcion planta = plantaSeleccionada();
            if (planta != null) {
                alSeleccionarPlanta.accept(planta.id());
            }
        });
        consultar.addActionListener(evento -> alConsultar.run());
    }

    /** Actualiza las plantas disponibles y deja un mensaje si no hay registros. */
    public void mostrarPlantas(List<PlantaOpcion> plantas) {
        selectorPlanta.removeAllItems();
        for (PlantaOpcion planta : plantas) {
            selectorPlanta.addItem(planta);
        }
        consultar.setEnabled(!plantas.isEmpty());
        if (plantas.isEmpty()) {
            contenido.setText("No hay plantas registradas para consultar.");
            mostrarLotes(List.of());
        }
    }

    /** Devuelve la planta que el usuario escogió en la lista. */
    public PlantaOpcion plantaSeleccionada() {
        return (PlantaOpcion) selectorPlanta.getSelectedItem();
    }

    /** Devuelve el lote cuyo estado se debe revisar antes de cosechar. */
    public LoteEstadoOpcion loteSeleccionado() {
        return (LoteEstadoOpcion) selectorLote.getSelectedItem();
    }

    /** Muestra el lote general y los lotes propios de la planta seleccionada. */
    public void mostrarLotes(List<LoteEstadoOpcion> lotes) {
        selectorLote.removeAllItems();
        selectorLote.addItem(
            new LoteEstadoOpcion(0, "Solo consultar guía general", null));
        for (LoteEstadoOpcion lote : lotes) {
            selectorLote.addItem(lote);
        }
    }

    /** Despliega las recomendaciones preparadas por el controlador. */
    public void mostrarGuia(String texto) {
        contenido.setText(texto);
        contenido.setCaretPosition(0);
    }

    /** Informa de una consulta fallida sin ocultar el mensaje recibido. */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Cuidados y cosecha", JOptionPane.ERROR_MESSAGE);
    }

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        controles = new javax.swing.JPanel();
        etiquetaPlanta = new javax.swing.JLabel();
        selectorPlanta = new javax.swing.JComboBox<>();
        etiquetaLote = new javax.swing.JLabel();
        selectorLote = new javax.swing.JComboBox<>();
        consultar = new javax.swing.JButton();
        scrollContenido = new javax.swing.JScrollPane();
        contenido = new javax.swing.JTextArea();

        setLayout(new java.awt.BorderLayout());

        controles.setLayout(new java.awt.FlowLayout());

        etiquetaPlanta.setText("Planta");
        controles.add(etiquetaPlanta);
        controles.add(selectorPlanta);

        etiquetaLote.setText("Lote para revisar cosecha");
        controles.add(etiquetaLote);
        controles.add(selectorLote);

        consultar.setText("Consultar cuidados y cosecha (CU-07 / CU-08)");
        controles.add(consultar);
        add(controles, java.awt.BorderLayout.NORTH);

        scrollContenido.setViewportView(contenido);
        add(scrollContenido, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel controles;
    private javax.swing.JTextArea contenido;
    private javax.swing.JLabel etiquetaLote;
    private javax.swing.JLabel etiquetaPlanta;
    private javax.swing.JScrollPane scrollContenido;
    private javax.swing.JComboBox<PlantaOpcion> selectorPlanta;
    private javax.swing.JComboBox<LoteEstadoOpcion> selectorLote;
    private javax.swing.JButton consultar;
    // End of variables declaration//GEN-END:variables
}
