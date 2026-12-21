package servicios;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Reenvía al contrato Validable las comprobaciones propias de cada entidad. */
public class ServicioValidacion {
    /** Ejecuta la misma validación sin conocer la clase concreta de la entidad. */
    public List<String> validarEntidad(Validable entidad) {
        return entidad.validar();
    }
}
