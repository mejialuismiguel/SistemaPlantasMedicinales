package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.catalogo.PlantaFicha;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteEstadoOpcion;
import servicios.ServicioCultivos;
import servicios.ServicioPlantas;
import vista.GuiasJFrame;

public class ControladorGuias {
    private final GuiasJFrame vista;
    private final ServicioPlantas servicioPlantas;
    private final ServicioCultivos servicioCultivos;
    private final int agricultorId;

    public ControladorGuias(GuiasJFrame vista, ServicioPlantas servicioPlantas,
            ServicioCultivos servicioCultivos, int agricultorId) {
        this.vista = vista;
        this.servicioPlantas = servicioPlantas;
        this.servicioCultivos = servicioCultivos;
        this.agricultorId = agricultorId;

        try {
            List<PlantaOpcion> plantas = servicioPlantas.listar().stream()
                .map(planta -> new PlantaOpcion(planta.id(), planta.nombreComun()))
                .toList();
            vista.mostrarPlantas(plantas);
            vista.setAcciones(this::seleccionarPlanta, this::consultar);
            PlantaOpcion seleccionada = vista.plantaSeleccionada();
            if (seleccionada != null) {
                seleccionarPlanta(seleccionada.id());
            }
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    private void seleccionarPlanta(int plantaId) {
        try {
            vista.mostrarLotes(
                servicioCultivos.listarLotesPorPlanta(plantaId, agricultorId));
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    private void consultar() {
        try {
            PlantaOpcion seleccionada = vista.plantaSeleccionada();
            if (seleccionada == null) {
                vista.mostrarError("Seleccione una planta");
                return;
            }
            PlantaFicha planta = servicioPlantas.buscarPorId(seleccionada.id());
            if (planta == null) {
                vista.mostrarError("La planta seleccionada ya no existe");
                return;
            }
            StringBuilder texto = new StringBuilder()
                .append("Planta: ").append(planta.nombreComun()).append('\n')
                .append("Riego: ").append(planta.riego()).append('\n')
                .append("Luz: ").append(planta.luzSolar()).append('\n')
                .append("Suelo: ").append(planta.tipoSuelo()).append('\n')
                .append("Época de cosecha: ").append(planta.epocaCosecha()).append('\n')
                .append("Horario de cosecha: ").append(planta.horarioCosecha()).append('\n')
                .append("Técnica de corte: ").append(planta.tecnicaCorte());

            LoteEstadoOpcion lote = vista.loteSeleccionado();
            if (lote != null && lote.id() > 0
                    && !"COSECHA".equals(lote.codigoEtapa())) {
                texto.append("\n\nEl lote ").append(lote.nombre())
                    .append(" aún no está en la etapa de cosecha (etapa actual: ")
                    .append(lote.codigoEtapa() == null
                        ? "sin avances registrados" : lote.codigoEtapa())
                    .append(").");
            }
            vista.mostrarGuia(texto.toString());
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    private void mostrarError(Exception error) {
        vista.mostrarError(error.getMessage() == null
            ? "No se pudo consultar la guía"
            : error.getMessage());
    }
}
