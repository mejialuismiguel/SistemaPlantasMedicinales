package modelo.catalogo;
import java.util.*;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Entidad de dominio que reúne los datos de una planta medicinal. */
public class PlantaMedicinal {
    int idPlanta;
    String nombreComun;
    String nombreCientifico;
    String propiedadesMedicinales;
    String riego;
    String luzSolar;
    String tipoSuelo;
    String epocaCosecha;
    String horarioCosecha;
    String tecnicaCorte;
    Set<String> partesAprovechables = new HashSet<>();

}
