package interfaces;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Contrato para objetos que pueden revisar sus datos y reportar errores. */
public interface Validable {
    /**
     * Comprueba los datos del objeto y devuelve los problemas encontrados.
     * Una lista vacía significa que esta validación no encontró errores.
     */
    List<String> validar();
}
