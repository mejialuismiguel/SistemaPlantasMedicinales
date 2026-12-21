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
 * Datos de una fotografía y del registro al que pertenece.
 * Solo uno de {@code idAvance}, {@code idSolicitud} o
 * {@code idSolicitudEvidencia} debe tener valor; Schema.java impone esta regla.
 */
public class Fotografia {int idFotografia;String nombreArchivo,rutaRelativa,formato;long tamanoBytes;Integer idAvance,idSolicitud,idSolicitudEvidencia;}
