package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteFicha;
import servicios.ServicioCultivos;
import vista.LotesJFrame;

public class ControladorLotes {
    private final LotesJFrame vista;
    private final ServicioCultivos servicio;
    private final int agricultorId;

    public ControladorLotes(LotesJFrame vista, ServicioCultivos servicio,
            int agricultorId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agricultorId = agricultorId;
        vista.setAccionRegistro(this::registrar);
        actualizar();
    }

    private void registrar() {
        try {
            List<PlantaOpcion> plantas = servicio.listarPlantas();
            if (plantas.isEmpty()) {
                vista.mostrarError("Registre primero al menos una planta");
                return;
            }
            Optional<LoteFicha> lote = vista.solicitarRegistro(plantas);
            if (lote.isEmpty()) {
                return;
            }
            servicio.registrarLote(lote.get(), agricultorId);
            actualizar();
            vista.mostrarMensaje("Lote registrado correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void actualizar() {
        try {
            vista.mostrarLotes(servicio.listarLotes(agricultorId));
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    private void mostrarError(Exception error) {
        vista.mostrarError(error.getMessage() == null
            ? "No se pudo completar la operación"
            : error.getMessage());
    }
}
