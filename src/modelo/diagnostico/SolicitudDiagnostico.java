package modelo.diagnostico;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class SolicitudDiagnostico implements Validable {int idSolicitud,idLote;String descripcionSintomas;EstadoSolicitud estado=EstadoSolicitud.PENDIENTE;public List<String> validar(){return descripcionSintomas==null||descripcionSintomas.length()<10?List.of("Síntomas insuficientes"):List.of();}boolean puedeCambiarA(EstadoSolicitud s){return estado==EstadoSolicitud.PENDIENTE&&(s==EstadoSolicitud.REQUIERE_INFORMACION||s==EstadoSolicitud.DIAGNOSTICADA)||estado==EstadoSolicitud.REQUIERE_INFORMACION&&s==EstadoSolicitud.PENDIENTE;}}
