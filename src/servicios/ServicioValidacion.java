package servicios;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Ejemplo de despacho polimórfico mediante la interfaz Validable.
 * No participa en los flujos principales, que aplican las validaciones dentro
 * de los formularios; se conserva como ejemplo académico de la interfaz.
 */
public class ServicioValidacion {
    /** Ejecuta la misma validación sin conocer la clase concreta de la entidad. */
    public List<String> validarEntidad(Validable entidad) {
        return entidad.validar();
    }
}
