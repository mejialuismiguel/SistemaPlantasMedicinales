package controlador;

import java.util.List;
import java.util.Optional;
import modelo.cultivo.LoteFicha;
import modelo.diagnostico.RegistroSolicitudDiagnostico;
import servicios.ServicioDiagnosticos;
import vista.SolicitarDiagnosticoJFrame;

/** Coordina el envío de solicitudes de diagnóstico del agricultor autenticado. */
public class ControladorSolicitudDiagnostico {
    private final SolicitarDiagnosticoJFrame vista;
    private final ServicioDiagnosticos servicio;
    private final int agricultorId;

    /** Conecta el botón de envío con la preparación y validación del registro. */
    public ControladorSolicitudDiagnostico(
            SolicitarDiagnosticoJFrame vista, ServicioDiagnosticos servicio,
            int agricultorId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agricultorId = agricultorId;
        // La vista solo inicia el flujo; la propiedad del lote se determina aquí.
        vista.setAccionEnviar(this::enviar);
    }

    /** Carga los lotes propios, recoge el formulario y envía la solicitud. */
    private void enviar() {
        try {
            List<LoteFicha> lotes = servicio.listarLotesAgricultor(agricultorId);
            if (lotes.isEmpty()) {
                // No se puede crear una solicitud sin un lote propio al cual asociarla.
                vista.mostrarError("Registre primero un lote de siembra");
                return;
            }
            Optional<RegistroSolicitudDiagnostico> solicitud =
                vista.solicitar(lotes);
            if (solicitud.isEmpty()) {
                // Cancelar cualquiera de los diálogos no crea una solicitud parcial.
                return;
            }
            servicio.registrarSolicitud(solicitud.get(), agricultorId);
            vista.mostrarMensaje("Solicitud enviada correctamente");
        } catch (Exception error) {
            vista.mostrarError(error.getMessage() == null
                ? "No se pudo enviar la solicitud"
                : error.getMessage());
        }
    }
}
