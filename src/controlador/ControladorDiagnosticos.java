package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import modelo.catalogo.AfeccionOpcion;
import modelo.diagnostico.RegistroDiagnostico;
import modelo.diagnostico.SolicitudDiagnosticoFicha;
import modelo.diagnostico.SolicitudDiagnosticoPendiente;
import servicios.ServicioDiagnosticos;
import vista.DiagnosticosJFrame;

public class ControladorDiagnosticos {
    private final DiagnosticosJFrame vista;
    private final ServicioDiagnosticos servicio;
    private final int agronomoId;

    public ControladorDiagnosticos(DiagnosticosJFrame vista,
            ServicioDiagnosticos servicio, int agronomoId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agronomoId = agronomoId;
        vista.setAcciones(this::evaluar, this::solicitarEvidencia);
        actualizar();
    }

    private void evaluar() {
        OptionalInt seleccion = vista.solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            int solicitudId = seleccion.getAsInt();
            SolicitudDiagnosticoPendiente solicitud =
                servicio.obtenerPendiente(solicitudId);
            List<AfeccionOpcion> afecciones =
                servicio.listarAfeccionesParaSolicitud(solicitudId);
            Optional<RegistroDiagnostico> registro =
                vista.solicitarDiagnostico(solicitud, afecciones);
            if (registro.isEmpty()) {
                return;
            }
            servicio.emitirDiagnostico(
                solicitudId, agronomoId, registro.get());
            actualizar();
            vista.mostrarMensaje("Diagnóstico registrado correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void solicitarEvidencia() {
        OptionalInt seleccion = vista.solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            int solicitudId = seleccion.getAsInt();
            SolicitudDiagnosticoPendiente solicitud =
                servicio.obtenerPendiente(solicitudId);
            Optional<String> nota = vista.solicitarNotaEvidencia(solicitud);
            if (nota.isEmpty()) {
                return;
            }
            servicio.solicitarMasEvidencia(
                solicitudId, agronomoId, nota.get());
            actualizar();
            vista.mostrarMensaje("Solicitud de evidencia enviada");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    private void actualizar() {
        try {
            List<SolicitudDiagnosticoFicha> solicitudes =
                servicio.listarPendientes();
            vista.mostrarSolicitudes(solicitudes);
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
