package modelo.diagnostico;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class Diagnostico implements Validable {int idDiagnostico,idSolicitud,idAgronomo,idAfeccion;String descripcionDiagnostico,tratamiento;public List<String> validar(){return descripcionDiagnostico==null||tratamiento==null||descripcionDiagnostico.length()<10||tratamiento.length()<10?List.of("Diagnóstico o tratamiento incompleto"):List.of();}}
