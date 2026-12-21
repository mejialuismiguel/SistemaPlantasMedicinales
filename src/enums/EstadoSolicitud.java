package enums;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Estados que describen el avance de una solicitud de diagnóstico. */
public enum EstadoSolicitud {PENDIENTE,REQUIERE_INFORMACION,DIAGNOSTICADA}
