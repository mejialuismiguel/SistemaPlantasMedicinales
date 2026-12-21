package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Usuario que administra sus cultivos y consulta sus diagnósticos. */
public class Agricultor extends Usuario {
    /** Identifica el rol que se utiliza en la sesión y la base de datos. */
    @Override
    public String getRol() {
        return "AGRICULTOR";
    }

    /** Permite al agricultor gestionar cultivos y sus diagnósticos. */
    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.GESTIONAR_CULTIVOS
            || permiso == Permiso.SOLICITAR_DIAGNOSTICOS
            || permiso == Permiso.CONSULTAR_DIAGNOSTICOS;
    }
}
