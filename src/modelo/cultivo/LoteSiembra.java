package modelo.cultivo;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Entidad de dominio de un lote.
 * {@code idAgricultor} e {@code idPlanta} enlazan el lote con su propietario y
 * cultivo; en SQLite esas relaciones se protegen con claves foráneas.
 */
public class LoteSiembra {
    int idLote;
    int idAgricultor;
    int idPlanta;
    String nombre;
    LocalDate fechaSiembra;
    Integer idEtapaActual;
}
