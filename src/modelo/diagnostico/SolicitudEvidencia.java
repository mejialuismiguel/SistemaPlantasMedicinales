package modelo.diagnostico;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class SolicitudEvidencia implements Validable {int idSolicitudEvidencia,idSolicitud,idAgronomo;String nota,comentarioRespuesta;LocalDateTime fechaSolicitud,fechaRespuesta;public List<String> validar(){return nota==null||nota.length()<10?List.of("Nota insuficiente"):List.of();}boolean tieneRespuesta(){return fechaRespuesta!=null;}}
