package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteFicha;
import servicios.ServicioCultivos;
import vista.LotesJFrame;

/** Coordina el alta y la lista de lotes propios del agricultor. */
public class ControladorLotes {
    private final LotesJFrame vista;
    private final ServicioCultivos servicio;
    private final int agricultorId;

    /** Conecta el botón de registro y carga los lotes de esta cuenta. */
    public ControladorLotes(LotesJFrame vista, ServicioCultivos servicio,
            int agricultorId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agricultorId = agricultorId;
        // El evento solo delega la operación; este controlador conserva el ID del dueño.
        vista.setAccionRegistro(this::registrar);
        actualizar();
    }

    /** Comprueba que haya plantas y registra un lote para el usuario actual. */
    private void registrar() {
        try {
            List<PlantaOpcion> plantas = servicio.listarPlantas();
            if (plantas.isEmpty()) {
                // El lote necesita una planta existente para crear la asociación.
                vista.mostrarError("Registre primero al menos una planta");
                return;
            }
            Optional<LoteFicha> lote = vista.solicitarRegistro(plantas);
            if (lote.isEmpty()) {
                return;
            }
            // El servicio recibe el ID autenticado, no uno tomado del formulario.
            servicio.registrarLote(lote.get(), agricultorId);
            actualizar();
            vista.mostrarMensaje("Lote registrado correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    /** Recarga la tabla filtrando por el identificador del agricultor. */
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
