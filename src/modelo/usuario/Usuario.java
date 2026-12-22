package modelo.usuario;
import java.util.*;
import java.time.*;
import enums.*;
import interfaces.Autorizable;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación de herencia
// Aplicación de clases abstractas
/**
 * Abstracción común de las cuentas: evita crear un usuario sin rol concreto y
 * obliga a cada especialización a definir rol y permisos. Sus subclases son
 * {@link Agricultor} y {@link PersonalTecnico}. Tras autenticar, {@code Main}
 * crea el subtipo correspondiente y consulta sus permisos mediante
 * {@link Autorizable}.
 */
public abstract class Usuario implements Autorizable {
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
    @Override
    public abstract boolean tienePermiso(Permiso permiso);

    /** Comprueba si el plazo de bloqueo de la cuenta todavía está vigente. */
    public boolean estaBloqueado() {
        return bloqueoHasta != null && bloqueoHasta.isAfter(LocalDateTime.now());
    }
}
