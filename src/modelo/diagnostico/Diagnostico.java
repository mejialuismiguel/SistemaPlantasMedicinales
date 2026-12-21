package modelo.diagnostico;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Diagnóstico emitido por un agrónomo para una solicitud y una afección.
 * Sus IDs representan las asociaciones que SQLite protege con claves foráneas.
 */
public class Diagnostico implements Validable {
    int idDiagnostico;
    int idSolicitud;
    int idAgronomo;
    int idAfeccion;
    String descripcionDiagnostico;
    String tratamiento;

    /** Asegura que el diagnóstico y el tratamiento tengan contenido mínimo. */
    @Override
    public List<String> validar() {
        return descripcionDiagnostico == null || tratamiento == null
                || descripcionDiagnostico.length() < 10
                || tratamiento.length() < 10
            ? List.of("Diagnóstico o tratamiento incompleto") : List.of();
    }
}
