package vista;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.cultivo.AvanceFicha;
import modelo.cultivo.EtapaOpcion;
import modelo.cultivo.LoteFicha;
import modelo.cultivo.RegistroAvance;

/** Vista para consultar y registrar avances de crecimiento. */
public class AvancesJFrame extends JPanel {
    private final DefaultTableModel modelo;
    /** Prepara la tabla, etiquetas y controles del formulario. */
    public AvancesJFrame() {
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Permite que el controlador procese el clic sin poner reglas aquí. */
    public void setAccionRegistro(Runnable alRegistrar) {
        registrar.addActionListener(evento -> alRegistrar.run());
    }

    /** Reemplaza el contenido de la tabla con los avances recibidos. */
    public void mostrarAvances(List<AvanceFicha> avances) {
        modelo.setRowCount(0);
        for (AvanceFicha avance : avances) {
            modelo.addRow(new Object[]{
                avance.id(), avance.nombreLote(), avance.fechaObservacion(),
                avance.alturaPromedio(), avance.nombreEtapa()
            });
        }
    }

    /**
     * Primero captura lote, fecha, altura y etapa; después ofrece adjuntar
     * una fotografía. Si se cancela el selector, todavía se puede confirmar
     * que el avance se guarde sin imagen.
     */
    public Optional<RegistroAvance> solicitarRegistro(List<LoteFicha> lotes,
            List<EtapaOpcion> etapas) {
        RegistrarAvanceJPanel formulario = new RegistrarAvanceJPanel();
        formulario.cargarOpciones(lotes, etapas);

        if (!DialogoPersonalizado.confirmarFormulario(
                this, "Registrar avance", formulario)) {
            return Optional.empty();
        }

        Path fotografia = elegirFotografia();
        if (fotografia == null && !DialogoPersonalizado.confirmarSiNo(
                this, "Sin fotografía",
                "¿Guardar el avance sin fotografía?")) {
            return Optional.empty();
        }

        LoteFicha lote = formulario.loteSeleccionado();
        EtapaOpcion etapa = formulario.etapaSeleccionada();
        if (lote == null || etapa == null) {
            return Optional.of(new RegistroAvance(
                    0, formulario.fechaIngresada(), formulario.alturaIngresada(),
                    0, fotografia));
        }
        return Optional.of(new RegistroAvance(
                lote.id(), formulario.fechaIngresada(), formulario.alturaIngresada(),
                etapa.id(), fotografia));
    }

    /** Muestra una confirmación después de una operación correcta. */
    public void mostrarMensaje(String mensaje) {
        DialogoPersonalizado.mostrarMensaje(this, "Mensaje", mensaje);
    }

    /** Presenta errores de registro con el contexto de esta pantalla. */
    public void mostrarError(String mensaje) {
        DialogoPersonalizado.mostrarError(
            this, "Avances de crecimiento", mensaje);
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

        titulo.setText("Avances de crecimiento");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Lote", "Fecha", "Altura cm", "Etapa"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tabla.setAutoCreateRowSorter(true);
        scrollTabla.setViewportView(tabla);
        add(scrollTabla, java.awt.BorderLayout.CENTER);

        botones.setLayout(new java.awt.FlowLayout());
        registrar.setText("Registrar avance (CU-06)");
        botones.add(registrar);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    /** Abre el selector de archivos para adjuntar una foto opcional al avance. */
    private Path elegirFotografia() {
        JFileChooser selector = new JFileChooser();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return selector.getSelectedFile().toPath();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton registrar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    // End of variables declaration//GEN-END:variables
}
