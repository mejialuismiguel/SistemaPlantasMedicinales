package controlador;

import java.util.List;
import java.util.Optional;
import modelo.cultivo.LoteFicha;
import modelo.diagnostico.RegistroSolicitudDiagnostico;
import servicios.ServicioDiagnosticos;
import vista.SolicitarDiagnosticoJFrame;

public class ControladorSolicitudDiagnostico {
    private final SolicitarDiagnosticoJFrame vista;
    private final ServicioDiagnosticos servicio;
    private final int agricultorId;

    public ControladorSolicitudDiagnostico(
            SolicitarDiagnosticoJFrame vista, ServicioDiagnosticos servicio,
            int agricultorId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agricultorId = agricultorId;
        vista.setAccionEnviar(this::enviar);
    }

    private void enviar() {
        try {
            List<LoteFicha> lotes = servicio.listarLotesAgricultor(agricultorId);
            if (lotes.isEmpty()) {
                vista.mostrarError("Registre primero un lote de siembra");
                return;
            }
            Optional<RegistroSolicitudDiagnostico> solicitud =
                vista.solicitar(lotes);
            if (solicitud.isEmpty()) {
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
