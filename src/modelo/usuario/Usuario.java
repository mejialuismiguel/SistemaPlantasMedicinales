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
 * Abstracción común de las cuentas: evita crear un usuario sin rol concreto y
 * obliga a cada especialización a definir rol y permisos. Sus subclases son
 * {@link Agricultor} y {@link PersonalTecnico}; la autenticación activa aún
 * conserva el rol como texto en {@code plantas.Main}, sin crear estas instancias.
 */
public abstract class Usuario {
    int idUsuario;
    String nombre;
    String nombreUsuario;
    String claveHash;
    boolean activo = true;
    int intentosFallidos;
    LocalDateTime bloqueoHasta;

    // Aplicación de polimorfismo
    /**
     * Cada rol concreto devuelve su identificador.
     * Si se llama mediante una referencia {@code Usuario}, Java selecciona aquí
     * la implementación de la subclase concreta.
     */
    public abstract String getRol();

    /**
     * Cada subclase define sus acciones permitidas; es el contrato polimórfico
     * para consultar permisos sin preguntar primero qué clase tiene el usuario.
     */
    public abstract boolean tienePermiso(Permiso permiso);

    /** Comprueba si el plazo de bloqueo de la cuenta todavía está vigente. */
    public boolean estaBloqueado() {
        return bloqueoHasta != null && bloqueoHasta.isAfter(LocalDateTime.now());
    }
}
