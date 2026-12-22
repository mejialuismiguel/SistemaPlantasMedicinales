package modelo.catalogo;
import java.util.*;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación de asociaciones
/**
 * Modelo conceptual de la asociación planta–afección mediante sus IDs.
 * Schema.java protege la pareja con claves foráneas y una clave primaria
 * compuesta. Los flujos actuales consultan y guardan esta relación con JDBC;
 * no instancian esta clase.
 */
public class PlantaAfeccion {int idPlanta,idAfeccion;}
