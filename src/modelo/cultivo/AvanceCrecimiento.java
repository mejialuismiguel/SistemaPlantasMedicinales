package modelo.cultivo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class AvanceCrecimiento implements Validable {int idAvance,idLote,idEtapa;LocalDate fechaObservacion;double alturaPromedio;public List<String> validar(){return alturaPromedio<0.1||alturaPromedio>500?List.of("Altura fuera de rango"):List.of();}}
