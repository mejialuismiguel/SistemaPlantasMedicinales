package modelo.catalogo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación de asociaciones
/**
 * Representa una asociación planta–afección mediante sus dos identificadores.
 * La clave foránea y la unicidad de la pareja se implementan en PLANTA_AFECCION
 * dentro de Schema.java; aquí no se guardan copias de los objetos relacionados.
 */
public class PlantaAfeccion {int idPlanta,idAfeccion;}
