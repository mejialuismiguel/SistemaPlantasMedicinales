package servicios;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación interfaces
// Aplicación de polimorfismo
// Ejemplo aún no conectado a los flujos activos.
/**
 * Ejemplo de despacho polimórfico mediante la interfaz Validable.
 * No está conectado actualmente a los flujos principales, que validan sus DTOs
 * en cada servicio; se conserva como punto común para integrar esa estrategia.
 */
public class ServicioValidacion {
    /** Ejecuta la misma validación sin conocer la clase concreta de la entidad. */
    public List<String> validarEntidad(Validable entidad) {
        return entidad.validar();
    }
}
