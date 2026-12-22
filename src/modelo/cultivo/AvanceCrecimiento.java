package modelo.cultivo;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Entidad que registra una observación de crecimiento.
 * {@code idLote} y {@code idEtapa} identifican el lote y la etapa relacionados;
 * la base de datos comprueba que ambos registros existan.
 */
public class AvanceCrecimiento {
    int idAvance;
    int idLote;
    int idEtapa;
    LocalDate fechaObservacion;
    double alturaPromedio;
}
