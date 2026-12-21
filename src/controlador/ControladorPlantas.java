package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import modelo.catalogo.PlantaFicha;
import servicios.ServicioPlantas;
import vista.PlantasJFrame;

/** Coordina el registro, la edición y la actualización del catálogo de plantas. */
public class ControladorPlantas {
    private final PlantasJFrame vista;
    private final ServicioPlantas servicio;
    private final int usuarioId;

    /** Conecta las acciones y carga el catálogo para el usuario actual. */
    public ControladorPlantas(PlantasJFrame vista, ServicioPlantas servicio,
            int usuarioId) {
        this.vista = vista;
        this.servicio = servicio;
        this.usuarioId = usuarioId;
        // Los botones llaman a registrar/modificar y no acceden directamente al DAO.
        vista.setAcciones(this::registrar, this::modificar);
        actualizar();
    }

    /** Guarda una ficha nueva y ofrece editarla si su nombre ya existe. */
    private void registrar() {
        Optional<PlantaFicha> ficha = vista.solicitarFicha(null);
        if (ficha.isEmpty()) {
            return;
        }
        try {
            servicio.guardar(ficha.get(), usuarioId);
            actualizar();
            vista.mostrarMensaje("Ficha de planta registrada correctamente");
        } catch (ServicioPlantas.NombreCientificoDuplicadoException duplicada) {
            // Ofrece reutilizar la ficha existente en lugar de crear un duplicado.
            if (vista.confirmarEdicionDuplicada()) {
                modificar(duplicada.getPlantaExistenteId());
            } else {
                vista.mostrarError("Nombre científico duplicado");
            }
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    /** Busca la ficha seleccionada y guarda sus cambios si se confirman. */
    private void modificar(int id) {
        try {
            PlantaFicha actual = servicio.buscarPorId(id);
            if (actual == null) {
                // La fila pudo quedar obsoleta si el registro cambió desde otra acción.
                vista.mostrarError("La planta seleccionada ya no existe");
                actualizar();
                return;
            }
            Optional<PlantaFicha> ficha = vista.solicitarFicha(actual);
            if (ficha.isEmpty()) {
                return;
            }
            servicio.guardar(ficha.get(), usuarioId);
            actualizar();
            vista.mostrarMensaje("Ficha de planta modificada correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    /** Actualiza la tabla desde el servicio después de un cambio. */
    private void actualizar() {
        try {
            List<PlantaFicha> plantas = servicio.listar();
            vista.mostrarPlantas(plantas);
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    private void mostrarError(Exception error) {
        if (error instanceof ServicioPlantas.SinCambiosException) {
            vista.mostrarMensaje(error.getMessage());
        } else {
            vista.mostrarError(error.getMessage() == null
                ? "No se pudo completar la operación"
                : error.getMessage());
        }
    }
}
