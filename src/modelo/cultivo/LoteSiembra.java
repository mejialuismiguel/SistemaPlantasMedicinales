package modelo.cultivo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class LoteSiembra implements Validable {int idLote,idAgricultor,idPlanta;String nombre;LocalDate fechaSiembra;Integer idEtapaActual;public List<String> validar(){return fechaSiembra==null||fechaSiembra.isAfter(LocalDate.now())?List.of("Fecha de siembra inválida"):List.of();}}
