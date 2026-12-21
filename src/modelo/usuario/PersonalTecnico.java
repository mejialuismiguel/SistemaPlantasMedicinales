package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación de herencia
// Aplicación de clases abstractas
/**
 * Clase abstracta intermedia para agrónomos y administradores.
 * Separa capacidades compartidas del comportamiento específico de cada rol.
 */
public abstract class PersonalTecnico extends Usuario {
    /**
     * Expresa la capacidad común de gestión de catálogo.
     * Esta ayuda de modelo no está conectada actualmente a la navegación de Main.
     */
    public boolean puedeGestionarCatalogo() {
        return true;
    }
}
