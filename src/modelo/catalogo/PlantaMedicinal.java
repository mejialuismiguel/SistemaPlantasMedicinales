package modelo.catalogo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class PlantaMedicinal implements Validable {int idPlanta;String nombreComun,nombreCientifico,propiedadesMedicinales,riego,luzSolar,tipoSuelo,epocaCosecha,horarioCosecha,tecnicaCorte;Set<String> partesAprovechables=new HashSet<>();public List<String> validar(){List<String> e=new ArrayList<>();if(nombreComun==null||nombreComun.length()<3||nombreComun.length()>50)e.add("Nombre común inválido");if(nombreCientifico==null||!nombreCientifico.matches("(?U)\\p{L}+\\s+\\p{L}+"))e.add("Nombre científico inválido");if(partesAprovechables.isEmpty())e.add("Debe seleccionar partes");return e;}}
