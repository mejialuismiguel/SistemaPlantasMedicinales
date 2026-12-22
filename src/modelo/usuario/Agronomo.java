package modelo.usuario;
import java.util.*;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación de herencia
// Aplicación de polimorfismo
/**
 * Especialización técnica que gestiona el catálogo y atiende diagnósticos.
 * Sobrescribe los métodos abstractos de Usuario para expresar su rol.
 */
public class Agronomo extends PersonalTecnico {
    /** Devuelve el nombre propio del rol agrónomo. */
    @Override
    public String getRol() {
        return "AGRONOMO";
    }

    /**
     * Define los permisos de esta subclase; Java usa esta implementación si el
     * objeto se consulta mediante el tipo base Usuario.
     */
    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.GESTIONAR_CATALOGO
            || permiso == Permiso.GESTIONAR_DIAGNOSTICOS
            || permiso == Permiso.RECIBIR_NOTIFICACIONES;
    }
}
