package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Usuario técnico que gestiona el catálogo y atiende diagnósticos. */
public class Agronomo extends PersonalTecnico {
    /** Identifica el rol que se utiliza en la sesión y la base de datos. */
    @Override
    public String getRol() {
        return "AGRONOMO";
    }

    /** Permite gestionar el catálogo y atender solicitudes de diagnóstico. */
    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.GESTIONAR_CATALOGO
            || permiso == Permiso.GESTIONAR_DIAGNOSTICOS;
    }
}
