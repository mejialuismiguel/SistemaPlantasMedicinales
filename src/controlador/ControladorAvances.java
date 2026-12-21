package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import modelo.cultivo.EtapaOpcion;
import modelo.cultivo.LoteFicha;
import modelo.cultivo.RegistroAvance;
import servicios.ServicioCultivos;
import vista.AvancesJFrame;

/** Coordina el registro y la consulta de avances del agricultor autenticado. */
public class ControladorAvances {
    private final AvancesJFrame vista;
    private final ServicioCultivos servicio;
    private final int agricultorId;

    /** Vincula la vista y limita las operaciones al agricultor recibido. */
    public ControladorAvances(AvancesJFrame vista, ServicioCultivos servicio,
            int agricultorId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agricultorId = agricultorId;
        // El controlador se registra como reacción al botón, sin acoplar la vista al servicio.
        vista.setAccionRegistro(this::registrar);
        actualizar();
    }

    /** Comprueba que existan lotes y etapas antes de solicitar los datos. */
    private void registrar() {
        try {
            List<LoteFicha> lotes = servicio.listarLotesParaAvance(agricultorId);
            if (lotes.isEmpty()) {
                // Un avance siempre debe pertenecer a un lote del agricultor actual.
                vista.mostrarError("Registre primero un lote de siembra");
                return;
            }
            List<EtapaOpcion> etapas = servicio.listarEtapasActivas();
            if (etapas.isEmpty()) {
                vista.mostrarError("No hay etapas fenológicas activas");
                return;
            }
            Optional<RegistroAvance> registro =
                vista.solicitarRegistro(lotes, etapas);
            if (registro.isEmpty()) {
                // El formulario fue cancelado; se conserva la tabla sin cambios.
                return;
            }
            servicio.registrarAvance(registro.get(), agricultorId);
            actualizar();
            vista.mostrarMensaje("Avance registrado correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    /** Recarga solo los avances que pertenecen al agricultor actual. */
    private void actualizar() {
        try {
            vista.mostrarAvances(servicio.listarAvances(agricultorId));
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
