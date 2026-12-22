package vista;

import java.util.List;
import javax.swing.JDialog;
import modelo.catalogo.PlantaFicha;

/**
 * Diálogo para registrar una planta o editar una ficha existente. El mismo
 * formulario se reutiliza en ambos casos para mantener iguales los campos.
 */
public class RegistrarPlantaJDialog extends JDialog {
    private boolean aceptado;

    /** Crea el formulario e inicializa la lista de partes aprovechables. */
    public RegistrarPlantaJDialog(java.awt.Component parent) {
        super(parent == null ? null
                : javax.swing.SwingUtilities.getWindowAncestor(parent),
            java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    /** Indica si el usuario aceptó el formulario. */
    public boolean fueAceptado() {
        return aceptado;
    }


    /**
     * Deja los campos vacíos para un alta o precarga los valores de la ficha
     * existente para una modificación. También restaura sus partes seleccionadas.
     */
    public void configurar(PlantaFicha actual) {
        campoNombreComun.setText(actual == null ? "" : actual.nombreComun());
        campoNombreCientifico.setText(
            actual == null ? "" : actual.nombreCientifico());
        campoPropiedades.setText(
            actual == null ? "" : actual.propiedadesMedicinales());
        campoRiego.setText(actual == null ? "" : actual.riego());
        campoLuzSolar.setText(actual == null ? "" : actual.luzSolar());
        campoTipoSuelo.setText(actual == null ? "" : actual.tipoSuelo());
        campoEpocaCosecha.setText(actual == null ? "" : actual.epocaCosecha());
        campoHorarioCosecha.setText(
            actual == null ? "" : actual.horarioCosecha());
        campoTecnicaCorte.setText(actual == null ? "" : actual.tecnicaCorte());
        listaPartes.clearSelection();

        if (actual != null) {
            int[] seleccion = actual.partes().stream()
                .mapToInt(this::indiceParte)
                .filter(indice -> indice >= 0)
                .toArray();
            listaPartes.setSelectedIndices(seleccion);
        }
    }

    /**
     * Construye la ficha que recibirá la vista principal. Al editar, conserva
     * el identificador y el código; las reglas de negocio se validan después.
     */
    public PlantaFicha crearFicha(PlantaFicha actual) {
        return new PlantaFicha(
            actual == null ? 0 : actual.id(),
            actual == null ? null : actual.codigo(),
            campoNombreComun.getText(),
            campoNombreCientifico.getText(),
            campoPropiedades.getText(),
            campoRiego.getText(),
            campoLuzSolar.getText(),
            campoTipoSuelo.getText(),
            campoEpocaCosecha.getText(),
            campoHorarioCosecha.getText(),
            campoTecnicaCorte.getText(),
            listaPartes.getSelectedValuesList());
    }

    private void aceptarActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_aceptarActionPerformed
        aceptado = true;
        dispose();
    }//GEN-LAST:event_aceptarActionPerformed

    private void cancelarActionPerformed(java.awt.event.ActionEvent evento) {//GEN-FIRST:event_cancelarActionPerformed
        dispose();
    }//GEN-LAST:event_cancelarActionPerformed

    /** Busca la posición de una parte para restaurar su selección en la lista. */
    private int indiceParte(String parte) {
        for (int i = 0; i < listaPartes.getModel().getSize(); i++) {
            if (listaPartes.getModel().getElementAt(i).equals(parte)) {
                return i;
            }
        }
        return -1;
    }

    /** Inicializa los componentes administrados por el diseñador de NetBeans. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        datos = new javax.swing.JPanel();
        etiquetaNombreComun = new javax.swing.JLabel();
        campoNombreComun = new javax.swing.JTextField();
        etiquetaNombreCientifico = new javax.swing.JLabel();
        campoNombreCientifico = new javax.swing.JTextField();
        etiquetaPropiedades = new javax.swing.JLabel();
        campoPropiedades = new javax.swing.JTextField();
        etiquetaRiego = new javax.swing.JLabel();
        campoRiego = new javax.swing.JTextField();
        etiquetaLuzSolar = new javax.swing.JLabel();
        campoLuzSolar = new javax.swing.JTextField();
        etiquetaTipoSuelo = new javax.swing.JLabel();
        campoTipoSuelo = new javax.swing.JTextField();
        etiquetaEpocaCosecha = new javax.swing.JLabel();
        campoEpocaCosecha = new javax.swing.JTextField();
        etiquetaHorarioCosecha = new javax.swing.JLabel();
        campoHorarioCosecha = new javax.swing.JTextField();
        etiquetaTecnicaCorte = new javax.swing.JLabel();
        campoTecnicaCorte = new javax.swing.JTextField();
        panelPartes = new javax.swing.JPanel();
        etiquetaPartes = new javax.swing.JLabel();
        scrollPartes = new javax.swing.JScrollPane();
        listaPartes = new javax.swing.JList<>();
        botonesFormulario = new javax.swing.JPanel();
        aceptar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        datos.setLayout(new java.awt.GridLayout(9, 2, 8, 4));

        etiquetaNombreComun.setText("Nombre común");
        datos.add(etiquetaNombreComun);
        campoNombreComun.setColumns(28);
        datos.add(campoNombreComun);

        etiquetaNombreCientifico.setText("Nombre científico");
        datos.add(etiquetaNombreCientifico);
        campoNombreCientifico.setColumns(28);
        datos.add(campoNombreCientifico);

        etiquetaPropiedades.setText("Propiedades medicinales");
        datos.add(etiquetaPropiedades);
        campoPropiedades.setColumns(28);
        datos.add(campoPropiedades);

        etiquetaRiego.setText("Riego");
        datos.add(etiquetaRiego);
        campoRiego.setColumns(28);
        datos.add(campoRiego);

        etiquetaLuzSolar.setText("Luz solar");
        datos.add(etiquetaLuzSolar);
        campoLuzSolar.setColumns(28);
        datos.add(campoLuzSolar);

        etiquetaTipoSuelo.setText("Tipo suelo");
        datos.add(etiquetaTipoSuelo);
        campoTipoSuelo.setColumns(28);
        datos.add(campoTipoSuelo);

        etiquetaEpocaCosecha.setText("Época cosecha");
        datos.add(etiquetaEpocaCosecha);
        campoEpocaCosecha.setColumns(28);
        datos.add(campoEpocaCosecha);

        etiquetaHorarioCosecha.setText("Horario cosecha");
        datos.add(etiquetaHorarioCosecha);
        campoHorarioCosecha.setColumns(28);
        datos.add(campoHorarioCosecha);

        etiquetaTecnicaCorte.setText("Técnica corte");
        datos.add(etiquetaTecnicaCorte);
        campoTecnicaCorte.setColumns(28);
        datos.add(campoTecnicaCorte);
        getContentPane().add(datos, java.awt.BorderLayout.NORTH);

        panelPartes.setLayout(new java.awt.BorderLayout());
        etiquetaPartes.setText("Partes aprovechables");
        panelPartes.add(etiquetaPartes, java.awt.BorderLayout.NORTH);

        listaPartes.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = {
                "HOJA", "FLOR", "RAIZ", "TALLO", "FRUTO", "SEMILLA"
            };

            public int getSize() {
                return strings.length;
            }

            public String getElementAt(int index) {
                return strings[index];
            }
        });
        listaPartes.setSelectionMode(
            javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listaPartes.setVisibleRowCount(6);
        scrollPartes.setViewportView(listaPartes);
        panelPartes.add(scrollPartes, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelPartes, java.awt.BorderLayout.CENTER);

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
        getContentPane().add(botonesFormulario, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField campoEpocaCosecha;
    private javax.swing.JTextField campoHorarioCosecha;
    private javax.swing.JTextField campoLuzSolar;
    private javax.swing.JTextField campoNombreCientifico;
    private javax.swing.JTextField campoNombreComun;
    private javax.swing.JTextField campoPropiedades;
    private javax.swing.JTextField campoRiego;
    private javax.swing.JTextField campoTecnicaCorte;
    private javax.swing.JTextField campoTipoSuelo;
    private javax.swing.JButton aceptar;
    private javax.swing.JPanel botonesFormulario;
    private javax.swing.JButton cancelar;
    private javax.swing.JPanel datos;
    private javax.swing.JLabel etiquetaEpocaCosecha;
    private javax.swing.JLabel etiquetaHorarioCosecha;
    private javax.swing.JLabel etiquetaLuzSolar;
    private javax.swing.JLabel etiquetaNombreCientifico;
    private javax.swing.JLabel etiquetaNombreComun;
    private javax.swing.JLabel etiquetaPartes;
    private javax.swing.JLabel etiquetaPropiedades;
    private javax.swing.JLabel etiquetaRiego;
    private javax.swing.JLabel etiquetaTecnicaCorte;
    private javax.swing.JLabel etiquetaTipoSuelo;
    private javax.swing.JList<String> listaPartes;
    private javax.swing.JPanel panelPartes;
    private javax.swing.JScrollPane scrollPartes;
    // End of variables declaration//GEN-END:variables
}
