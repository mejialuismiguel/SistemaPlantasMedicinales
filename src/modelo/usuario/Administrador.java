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
// Aplicación de polimorfismo
/**
 * Especialización de usuario técnico para administrar el catálogo.
 * Sus métodos sobrescriben el contrato de Usuario con el comportamiento del rol.
 */
public class Administrador extends PersonalTecnico {
    /** Devuelve el nombre propio del rol administrador. */
    @Override
    public String getRol() {
        return "ADMINISTRADOR";
    }

    /**
     * Determina los permisos de esta subclase; una llamada por tipo Usuario
     * ejecutaría esta versión mediante despacho dinámico.
     */
    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.GESTIONAR_CATALOGO;
    }
}
