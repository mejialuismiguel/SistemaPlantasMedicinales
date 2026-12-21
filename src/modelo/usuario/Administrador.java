package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Usuario técnico con permisos para gestionar el catálogo. */
public class Administrador extends PersonalTecnico {
    /** Identifica el rol que se utiliza en la sesión y la base de datos. */
    @Override
    public String getRol() {
        return "ADMINISTRADOR";
    }

    /** Restringe al administrador a la gestión del catálogo. */
    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.GESTIONAR_CATALOGO;
    }
}
