package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import modelo.catalogo.AfeccionFicha;
import modelo.catalogo.PlantaOpcion;
import servicios.ServicioAfecciones;
import vista.PlagasJFrame;

/** Coordina el formulario de afecciones con la consulta y el guardado del catálogo. */
public class ControladorAfecciones {
    private final PlagasJFrame vista;
    private final ServicioAfecciones servicio;

    /** Conecta los botones con sus operaciones y carga el catálogo inicial. */
    public ControladorAfecciones(PlagasJFrame vista, ServicioAfecciones servicio) {
        this.vista = vista;
        this.servicio = servicio;
        // Los métodos del controlador quedan como acciones de los botones.
        vista.setAcciones(this::registrar, this::consultar);
        actualizar();
    }

    /** Recoge el formulario, guarda la afección y refresca la tabla. */
    private void registrar() {
        try {
            List<PlantaOpcion> plantas = servicio.listarPlantas();
            if (plantas.isEmpty()) {
                // Una afección sin planta relacionada no cumpliría el requisito del catálogo.
                vista.mostrarError("Registre primero al menos una planta");
                return;
            }
            Optional<AfeccionFicha> ficha = vista.solicitarRegistro(plantas);
            if (ficha.isEmpty()) {
                // El usuario cerró el diálogo; no se debe guardar nada.
                return;
            }
            servicio.registrar(ficha.get());
            actualizar();
            vista.mostrarMensaje("Afección registrada correctamente");
        } catch (Exception error) {
            mostrarError(error);
        }
    }

    /** Busca afecciones por nombre sin mezclar la consulta con la vista. */
    private void consultar() {
        Optional<String> filtro = vista.solicitarFiltro();
        if (filtro.isEmpty()) {
            // Cancelar la búsqueda no es un error ni requiere consultar la base.
            return;
        }
        try {
            vista.mostrarResultados(servicio.buscarPorNombre(filtro.get()));
        } catch (SQLException error) {
            mostrarError(error);
        }
    }

    /** Vuelve a consultar la fuente de datos después de un cambio. */
    private void actualizar() {
        try {
            vista.mostrarAfecciones(servicio.listar());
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
