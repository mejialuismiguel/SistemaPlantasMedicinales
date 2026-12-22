package modelo.diagnostico;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Diagnóstico emitido por un agrónomo para una solicitud y una afección.
 * Sus IDs representan las asociaciones que SQLite protege con claves foráneas.
 */
public class Diagnostico {
    int idDiagnostico;
    int idSolicitud;
    int idAgronomo;
    int idAfeccion;
    String descripcionDiagnostico;
    String tratamiento;
}
