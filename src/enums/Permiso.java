package enums;
import java.util.*;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Acciones que pueden asignarse a los distintos roles de usuario. */
public enum Permiso {
    GESTIONAR_CATALOGO,
    GESTIONAR_DIAGNOSTICOS,
    GESTIONAR_CULTIVOS,
    SOLICITAR_DIAGNOSTICOS,
    CONSULTAR_DIAGNOSTICOS,
    RECIBIR_NOTIFICACIONES
}
