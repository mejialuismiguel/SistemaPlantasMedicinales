package vista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteEstadoOpcion;

/** Vista para consultar los cuidados de una planta y la etapa de un lote. */
public class GuiasJFrame extends JPanel {
    private final Connection conexion;
    private final int agricultorId;

    /** Constructor que utiliza el diseñador de NetBeans. */
    public GuiasJFrame() {
        this(null, 0);
    }

    /** Construye la pantalla y carga las plantas cuando hay conexión. */
    public GuiasJFrame(Connection conexion, int agricultorId) {
        this.conexion = conexion;
        this.agricultorId = agricultorId;
        initComponents();
        if (conexion != null) {
            try {
                cargarPlantas();
            } catch (SQLException error) {
                mostrarError("No se pudieron cargar las plantas: "
                    + error.getMessage());
            }
        }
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

    /** Despliega las recomendaciones consultadas por este formulario. */
    public void mostrarGuia(String texto) {
        contenido.setText(texto);
        contenido.setCaretPosition(0);
    }

    private void cargarPlantas() throws SQLException {
        List<PlantaOpcion> plantas = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT ID_PLANTA,NOMBRE_COMUN FROM PLANTA_MEDICINAL "
                + "ORDER BY NOMBRE_COMUN,ID_PLANTA");
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                plantas.add(new PlantaOpcion(
                    resultado.getInt("ID_PLANTA"),
                    resultado.getString("NOMBRE_COMUN")));
            }
        }
        mostrarPlantas(plantas);
    }

    /** Actualiza la lista con los lotes propios de la planta elegida. */
    private void selectorPlantaActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_selectorPlantaActionPerformed
        PlantaOpcion planta = plantaSeleccionada();
        if (planta == null || conexion == null) {
            return;
        }
        List<LoteEstadoOpcion> lotes = new ArrayList<>();
        String consulta = "SELECT l.ID_LOTE,l.NOMBRE,e.CODIGO "
            + "FROM LOTE_SIEMBRA l LEFT JOIN ETAPA_FENOLOGICA e "
            + "ON e.ID_ETAPA=l.ID_ETAPA_ACTUAL "
            + "WHERE l.ID_PLANTA=? AND l.ID_AGRICULTOR=? ORDER BY l.ID_LOTE";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, planta.id());
            sentencia.setInt(2, agricultorId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lotes.add(new LoteEstadoOpcion(
                        resultado.getInt("ID_LOTE"),
                        resultado.getString("NOMBRE"),
                        resultado.getString("CODIGO")));
                }
            }
            mostrarLotes(lotes);
        } catch (SQLException error) {
            mostrarError("No se pudieron cargar los lotes: "
                + error.getMessage());
        }
    }//GEN-LAST:event_selectorPlantaActionPerformed

    /** Muestra los cuidados de la planta y advierte si el lote no está para cosecha. */
    private void consultarActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_consultarActionPerformed
        PlantaOpcion seleccionada = plantaSeleccionada();
        if (seleccionada == null) {
            mostrarError("Seleccione una planta");
            return;
        }
        String consulta = "SELECT NOMBRE_COMUN,RIEGO,LUZ_SOLAR,TIPO_SUELO,"
            + "EPOCA_COSECHA,HORARIO_COSECHA,TECNICA_CORTE "
            + "FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?";
        try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, seleccionada.id());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    mostrarError("La planta seleccionada ya no existe");
                    return;
                }
                StringBuilder texto = new StringBuilder()
                    .append("Planta: ").append(resultado.getString("NOMBRE_COMUN"))
                    .append('\n')
                    .append("Riego: ").append(resultado.getString("RIEGO"))
                    .append('\n')
                    .append("Luz: ").append(resultado.getString("LUZ_SOLAR"))
                    .append('\n')
                    .append("Suelo: ").append(resultado.getString("TIPO_SUELO"))
                    .append('\n')
                    .append("Época de cosecha: ")
                    .append(resultado.getString("EPOCA_COSECHA"))
                    .append('\n')
                    .append("Horario de cosecha: ")
                    .append(resultado.getString("HORARIO_COSECHA"))
                    .append('\n')
                    .append("Técnica de corte: ")
                    .append(resultado.getString("TECNICA_CORTE"));
                agregarAvisoCosecha(texto);
                mostrarGuia(texto.toString());
            }
        } catch (SQLException error) {
            mostrarError("No se pudo consultar la guía: "
                + error.getMessage());
        }
    }//GEN-LAST:event_consultarActionPerformed

    private void agregarAvisoCosecha(StringBuilder texto) {
        LoteEstadoOpcion lote = loteSeleccionado();
        if (lote != null && lote.id() > 0
                && !"COSECHA".equals(lote.codigoEtapa())) {
            texto.append("\n\nEl lote ").append(lote.nombre())
                .append(" aún no está en la etapa de cosecha (etapa actual: ")
                .append(lote.codigoEtapa() == null
                    ? "sin avances registrados" : lote.codigoEtapa())
                .append(").");
        }
    }

    /** Informa de una consulta fallida sin ocultar el mensaje recibido. */
    public void mostrarError(String mensaje) {
        ErrorJDialog dialogo = new ErrorJDialog(this);
        dialogo.setTitle("Cuidados y cosecha");
        dialogo.setMensaje(mensaje);
        dialogo.setVisible(true);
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
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        controles.setLayout(new java.awt.FlowLayout());

        etiquetaPlanta.setText("Planta");
        controles.add(etiquetaPlanta);
        selectorPlanta.addActionListener(
            new java.awt.event.ActionListener() {
                public void actionPerformed(
                        java.awt.event.ActionEvent evento) {
                    selectorPlantaActionPerformed(evento);
                }
            });
        controles.add(selectorPlanta);

        etiquetaLote.setText("Lote para revisar cosecha");
        controles.add(etiquetaLote);
        controles.add(selectorLote);

        consultar.setText("Consultar cuidados y cosecha (CU-07 / CU-08)");
        consultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                consultarActionPerformed(evento);
            }
        });
        controles.add(consultar);
        add(controles, java.awt.BorderLayout.NORTH);

        contenido.setEditable(false);
        contenido.setLineWrap(true);
        contenido.setWrapStyleWord(true);
        contenido.setText("Seleccione una planta para consultar sus cuidados.");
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
