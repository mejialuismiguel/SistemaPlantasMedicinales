package interfaces;

import enums.Permiso;

/** Define la consulta de permisos que cada rol implementa. */
public interface Autorizable {
    /** Indica si el rol puede realizar el permiso solicitado. */
    boolean tienePermiso(Permiso permiso);
}
