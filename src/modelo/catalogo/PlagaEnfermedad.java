package modelo.catalogo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class PlagaEnfermedad implements Validable {int idAfeccion;String nombre,tipo,sintomas,tratamientoSugerido;public List<String> validar(){return nombre==null||nombre.length()<3?List.of("Nombre de afección inválido"):List.of();}}
