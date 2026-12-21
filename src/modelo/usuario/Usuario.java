package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Base de los usuarios; define los datos de cuenta y el contrato de permisos. */
public abstract class Usuario {
    int idUsuario;
    String nombre;
    String nombreUsuario;
    String claveHash;
    boolean activo = true;
    int intentosFallidos;
    LocalDateTime bloqueoHasta;

    /** Cada rol concreto devuelve su identificador de rol. */
    public abstract String getRol();

    /** Cada rol define qué acciones puede realizar. */
    public abstract boolean tienePermiso(Permiso permiso);

    /** Comprueba si el plazo de bloqueo de la cuenta todavía está vigente. */
    public boolean estaBloqueado() {
        return bloqueoHasta != null && bloqueoHasta.isAfter(LocalDateTime.now());
    }
}
