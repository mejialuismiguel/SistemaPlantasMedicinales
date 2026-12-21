package modelo.comun;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/**
 * Notificación dirigida a un usuario mediante {@code idUsuarioDestino}.
 * La base de datos usa esa asociación para consultar avisos de la cuenta correcta.
 */
public class Notificacion {int idNotificacion,idUsuarioDestino;String tipo,mensaje;boolean leida;}
