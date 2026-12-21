package modelo.cultivo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Etapa del ciclo de crecimiento que puede asignarse a un lote. */
public class EtapaFenologica {
    int idEtapa;
    int orden;
    String codigo;
    String nombre;
    boolean activo = true;
}
