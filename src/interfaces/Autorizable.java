package interfaces;

import enums.Permiso;

/**
 * Declara la consulta de permisos. Usuario implementa este contrato y cada rol
 * concreto define qué permisos concede.
 */
public interface Autorizable {
    /** Indica si el rol puede realizar el permiso solicitado. */
    boolean tienePermiso(Permiso permiso);
}
