package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Base común para los roles técnicos que trabajan con el catálogo. */
public abstract class PersonalTecnico extends Usuario {
    /** Agrupa la capacidad común de gestión de catálogo de los roles técnicos. */
    public boolean puedeGestionarCatalogo() {
        return true;
    }
}
