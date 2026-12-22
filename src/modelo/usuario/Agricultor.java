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
 * Especialización de Usuario para el manejo de cultivos y diagnósticos propios.
 * Sus sobrescrituras ilustran el comportamiento específico de este rol.
 */
public class Agricultor extends Usuario {
    /** Devuelve el nombre propio del rol agricultor. */
    @Override
    public String getRol() {
        return "AGRICULTOR";
    }

    /**
     * Define los permisos de esta subclase; Java elige esta versión al invocarla
     * mediante una referencia Usuario que contiene un Agricultor.
     */
    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.GESTIONAR_CULTIVOS
            || permiso == Permiso.SOLICITAR_DIAGNOSTICOS
            || permiso == Permiso.CONSULTAR_DIAGNOSTICOS
            || permiso == Permiso.RECIBIR_NOTIFICACIONES;
    }
}
