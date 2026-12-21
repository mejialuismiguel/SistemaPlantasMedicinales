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

/** Coordina la revisión de solicitudes y las acciones disponibles al agrónomo. */
public class ControladorDiagnosticos {
    private final DiagnosticosJFrame vista;
    private final ServicioDiagnosticos servicio;
    private final int agronomoId;

    /** Enlaza las acciones de la pantalla y presenta las solicitudes pendientes. */
    public ControladorDiagnosticos(DiagnosticosJFrame vista,
            ServicioDiagnosticos servicio, int agronomoId) {
        this.vista = vista;
        this.servicio = servicio;
        this.agronomoId = agronomoId;
        // Las referencias a métodos conectan los dos botones con sus flujos separados.
        vista.setAcciones(this::evaluar, this::solicitarEvidencia);
        actualizar();
    }

    /** Solicita los datos del diagnóstico y delega su registro al servicio. */
    private void evaluar() {
        OptionalInt seleccion = vista.solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            // Se vuelve a leer la solicitud desde el servicio para comprobar su estado actual.
            int solicitudId = seleccion.getAsInt();
            SolicitudDiagnosticoPendiente solicitud =
                servicio.obtenerPendiente(solicitudId);
            List<AfeccionOpcion> afecciones =
                servicio.listarAfeccionesParaSolicitud(solicitudId);
            Optional<RegistroDiagnostico> registro =
                vista.solicitarDiagnostico(solicitud, afecciones);
            if (registro.isEmpty()) {
                // No se cambia el estado si el agrónomo cancela el formulario.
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

    /** Registra una petición de evidencia y actualiza la bandeja del agrónomo. */
    private void solicitarEvidencia() {
        OptionalInt seleccion = vista.solicitudSeleccionada();
        if (seleccion.isEmpty()) {
            return;
        }
        try {
            // El servicio vuelve a comprobar que la solicitud siga pendiente.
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

    /** Recarga la lista para retirar solicitudes ya atendidas. */
    private void actualizar() {
        try {
            List<SolicitudDiagnosticoFicha> solicitudes =
                servicio.listarPendientes();
            // La tabla refleja el estado actualizado después de diagnosticar o pedir evidencia.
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
