package interfaces;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación interfaces
/**
 * Contrato común de validación que implementan algunas entidades de dominio.
 * Permite pedir validación sin que el llamador dependa de la clase concreta;
 * los servicios principales aún realizan sus propias validaciones directamente.
 */
public interface Validable {
    /**
     * Comprueba los datos del objeto y devuelve los problemas encontrados.
     * Una lista vacía significa que esta validación no encontró errores.
     */
    List<String> validar();
}
