package modelo.comun;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Entidad de dominio de una notificación dirigida a una cuenta de usuario. */
public class Notificacion {int idNotificacion,idUsuarioDestino;String tipo,mensaje;boolean leida;}
