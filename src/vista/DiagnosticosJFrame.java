package vista;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import modelo.catalogo.AfeccionOpcion;
import modelo.diagnostico.RegistroDiagnostico;
import modelo.diagnostico.SolicitudDiagnosticoFicha;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;

/** Vista para atender solicitudes de diagnóstico. */
public class DiagnosticosJFrame extends JPanel {
    private final DefaultTableModel modelo;
    /** Construye la pantalla de atención de solicitudes pendientes. */
    public DiagnosticosJFrame() {
        initComponents();
        modelo = (DefaultTableModel) tabla.getModel();
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Conecta las acciones de la pantalla con las operaciones del controlador. */
    public void setAcciones(Runnable alEvaluar, Runnable alSolicitarEvidencia) {
        evaluar.addActionListener(evento -> alEvaluar.run());
        solicitarEvidencia.addActionListener(
            evento -> alSolicitarEvidencia.run());
    }

    /** Presenta las solicitudes que un agrónomo puede atender. */
    public void mostrarSolicitudes(List<SolicitudDiagnosticoFicha> solicitudes) {
        modelo.setRowCount(0);
        for (SolicitudDiagnosticoFicha solicitud : solicitudes) {
            modelo.addRow(new Object[]{
                solicitud.id(), solicitud.codigo(), solicitud.nombreLote(),
                solicitud.fechaSolicitud(), solicitud.estado()
            });
        }
    }

    /** Devuelve el ID seleccionado; las tablas pueden ordenarse visualmente. */
    public OptionalInt solicitudSeleccionada() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            mostrarError("Seleccione una solicitud pendiente");
            return OptionalInt.empty();
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return OptionalInt.of((Integer) modelo.getValueAt(filaModelo, 0));
    }

    /**
     * Muestra el contexto de la solicitud, recoge afección, diagnóstico y
     * tratamiento, y devuelve los datos al controlador solo al confirmar.
     */
    public Optional<RegistroDiagnostico> solicitarDiagnostico(
            SolicitudDiagnosticoPendiente solicitud,
            List<AfeccionOpcion> afecciones) {
        if (afecciones.isEmpty()) {
            mostrarError("La planta de este lote no tiene afecciones asociadas");
            return Optional.empty();
        }
        EvaluarDiagnosticoJPanel formulario = new EvaluarDiagnosticoJPanel();
        formulario.configurar(solicitud, afecciones);

        if (!DialogoPersonalizado.confirmarFormulario(
                this, "Evaluar " + solicitud.codigo(), formulario)) {
            return Optional.empty();
        }
        AfeccionOpcion afeccion = formulario.afeccionSeleccionada();
        if (afeccion == null) {
            mostrarError("Seleccione una afección");
            return Optional.empty();
        }
        return Optional.of(new RegistroDiagnostico(
            afeccion.id(), formulario.descripcionIngresada(),
            formulario.tratamientoIngresado()));
    }

    /**
     * Abre el panel con los datos de la solicitud y captura la nota para el
     * agricultor. Una cancelación no envía la petición.
     */
    public Optional<String> solicitarNotaEvidencia(
            SolicitudDiagnosticoPendiente solicitud) {
        SolicitarEvidenciaJPanel formulario = new SolicitarEvidenciaJPanel();
        formulario.configurar(solicitud);

        if (!DialogoPersonalizado.confirmarFormulario(
                this, "Solicitar evidencia adicional", formulario)) {
            return Optional.empty();
        }
        return Optional.of(formulario.notaIngresada());
    }

    /** Confirma una operación completada. */
    public void mostrarMensaje(String mensaje) {
        DialogoPersonalizado.mostrarMensaje(this, "Mensaje", mensaje);
    }

    /** Explica errores relacionados con la atención de diagnósticos. */
    public void mostrarError(String mensaje) {
        DialogoPersonalizado.mostrarError(this, "Diagnósticos", mensaje);
    }

    /** Inicializa los componentes que NetBeans permite editar en modo Diseño. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();
        scrollTabla = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        botones = new javax.swing.JPanel();
        evaluar = new javax.swing.JButton();
        solicitarEvidencia = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        titulo.setText("Solicitudes pendientes");
        add(titulo, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Solicitud", "Lote", "Fecha", "Estado"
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
        evaluar.setText("Evaluar y emitir (CU-10)");
        botones.add(evaluar);
        solicitarEvidencia.setText("Solicitar más evidencia (CU-11)");
        botones.add(solicitarEvidencia);
        add(botones, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton evaluar;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JLabel titulo;
    private javax.swing.JButton solicitarEvidencia;
    // End of variables declaration//GEN-END:variables
}
