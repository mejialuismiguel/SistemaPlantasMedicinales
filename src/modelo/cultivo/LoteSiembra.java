package modelo.cultivo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Entidad de dominio de un lote y su fecha de siembra, que debe ser válida. */
public class LoteSiembra implements Validable {
    int idLote;
    int idAgricultor;
    int idPlanta;
    String nombre;
    LocalDate fechaSiembra;
    Integer idEtapaActual;

    /** Evita guardar lotes sin fecha o con una fecha de siembra futura. */
    @Override
    public List<String> validar() {
        return fechaSiembra == null || fechaSiembra.isAfter(LocalDate.now())
            ? List.of("Fecha de siembra inválida") : List.of();
    }
}
