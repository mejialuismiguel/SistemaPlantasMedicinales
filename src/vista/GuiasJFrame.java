package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteEstadoOpcion;

/** Vista para consultar los cuidados de una planta y la etapa de un lote. */
public class GuiasJFrame extends JPanel {
    private final JComboBox<PlantaOpcion> selectorPlanta = new JComboBox<>();
    private final JComboBox<LoteEstadoOpcion> selectorLote = new JComboBox<>();
    private final JLabel etiquetaPlanta = new JLabel("Planta");
    private final JLabel etiquetaLote = new JLabel("Lote para revisar cosecha");
    private final JButton consultar =
        new JButton("Consultar cuidados y cosecha (CU-07 / CU-08)");
    private final JTextArea contenido = new JTextArea();
    private final JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JScrollPane scrollContenido = new JScrollPane(contenido);

    /** Construye la pantalla de consulta de recomendaciones de cultivo. */
    public GuiasJFrame() {
        initComponents();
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

    /** Acomoda selectores, guía y etiquetas en la pantalla. */
    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenido.setEditable(false);
        contenido.setLineWrap(true);
        contenido.setWrapStyleWord(true);
        contenido.setText("Seleccione una planta para consultar sus cuidados.");

        controles.add(etiquetaPlanta);
        controles.add(selectorPlanta);
        controles.add(etiquetaLote);
        controles.add(selectorLote);
        controles.add(consultar);

        add(controles, BorderLayout.NORTH);
        add(scrollContenido, BorderLayout.CENTER);
    }
}
