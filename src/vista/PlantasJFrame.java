package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.util.Arrays;
import modelo.catalogo.PlantaFicha;

/** Vista del catálogo de plantas; no contiene acceso a datos ni reglas de negocio. */
public class PlantasJFrame extends JPanel {
    private static final String[] PARTES = {
        "HOJA", "FLOR", "RAIZ", "TALLO", "FRUTO", "SEMILLA"
    };

    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID", "Código", "Común", "Científico"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    private final JTable tabla = new JTable(modelo);
    private final JLabel titulo = new JLabel("Catálogo de plantas medicinales");
    private final JScrollPane scrollTabla = new JScrollPane(tabla);
    private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JButton registrar = new JButton("Registrar ficha (CU-01)");
    private final JButton modificar = new JButton("Modificar ficha (CU-02)");

    /** Prepara la tabla y las acciones del catálogo de plantas. */
    public PlantasJFrame() {
        initComponents();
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

    /** Recoge una ficha nueva o modificada y deja la validación al servicio. */
    public Optional<PlantaFicha> solicitarFicha(PlantaFicha actual) {
        String[] etiquetas = {
            "Nombre común", "Nombre científico", "Propiedades medicinales",
            "Riego", "Luz solar", "Tipo suelo", "Época cosecha",
            "Horario cosecha", "Técnica corte"
        };
        JTextField[] campos = new JTextField[etiquetas.length];
        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 6, 4, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;

        String[] valores = valores(actual);
        for (int i = 0; i < etiquetas.length; i++) {
            campos[i] = new JTextField(valores[i], 28);
            restricciones.gridx = 0;
            restricciones.gridy = i;
            restricciones.weightx = 0;
            formulario.add(new JLabel(etiquetas[i]), restricciones);
            restricciones.gridx = 1;
            restricciones.weightx = 1;
            formulario.add(campos[i], restricciones);
        }

        JList<String> listaPartes = new JList<>(PARTES);
        listaPartes.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listaPartes.setVisibleRowCount(PARTES.length);
        if (actual != null) {
            int[] seleccion = actual.partes().stream()
                .mapToInt(parte -> indiceParte(parte))
                .filter(indice -> indice >= 0)
                .toArray();
            listaPartes.setSelectedIndices(seleccion);
        }

        restricciones.gridx = 0;
        restricciones.gridy = etiquetas.length;
        restricciones.weightx = 0;
        formulario.add(new JLabel("Partes aprovechables"), restricciones);
        restricciones.gridx = 1;
        restricciones.weightx = 1;
        formulario.add(new JScrollPane(listaPartes), restricciones);

        String titulo = actual == null ? "Registrar planta" : "Modificar planta";
        int respuesta = JOptionPane.showConfirmDialog(
            this, formulario, titulo, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }

        return Optional.of(new PlantaFicha(
            actual == null ? 0 : actual.id(),
            actual == null ? null : actual.codigo(),
            campos[0].getText(),
            campos[1].getText(),
            campos[2].getText(),
            campos[3].getText(),
            campos[4].getText(),
            campos[5].getText(),
            campos[6].getText(),
            campos[7].getText(),
            campos[8].getText(),
            listaPartes.getSelectedValuesList()
        ));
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

    /** Distribuye la tabla y los botones principales del catálogo. */
    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabla.setAutoCreateRowSorter(true);
        add(titulo, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        botones.add(registrar);
        botones.add(modificar);
        add(botones, BorderLayout.SOUTH);
    }

    /** Prepara los valores del formulario vacío o de una ficha existente. */
    private String[] valores(PlantaFicha planta) {
        if (planta == null) {
            String[] vacios = new String[9];
            Arrays.fill(vacios, "");
            return vacios;
        }
        return new String[]{
            planta.nombreComun(),
            planta.nombreCientifico(),
            planta.propiedadesMedicinales(),
            planta.riego(),
            planta.luzSolar(),
            planta.tipoSuelo(),
            planta.epocaCosecha(),
            planta.horarioCosecha(),
            planta.tecnicaCorte()
        };
    }

    /** Traduce el nombre de una parte al índice que usa la lista visual. */
    private int indiceParte(String parte) {
        for (int i = 0; i < PARTES.length; i++) {
            if (PARTES[i].equals(parte)) {
                return i;
            }
        }
        return -1;
    }
}
