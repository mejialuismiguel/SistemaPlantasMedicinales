package modelo.cultivo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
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
public class AvanceCrecimiento implements Validable {
    int idAvance;
    int idLote;
    int idEtapa;
    LocalDate fechaObservacion;
    double alturaPromedio;

    /** Comprueba que la altura registrada esté dentro del rango permitido. */
    @Override
    public List<String> validar() {
        return alturaPromedio < 0.1 || alturaPromedio > 500
            ? List.of("Altura fuera de rango") : List.of();
    }
}
