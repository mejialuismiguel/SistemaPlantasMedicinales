package modelo.catalogo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación interfaces
/** Entidad de dominio que reúne y valida los datos de una planta medicinal. */
public class PlantaMedicinal implements Validable {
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

    /** Reúne errores básicos para impedir fichas sin nombre o partes útiles. */
    @Override
    public List<String> validar() {
        List<String> errores = new ArrayList<>();
        if (nombreComun == null || nombreComun.length() < 3
                || nombreComun.length() > 50) {
            errores.add("Nombre común inválido");
        }
        if (nombreCientifico == null
                || !nombreCientifico.matches("(?U)\\p{L}+\\s+\\p{L}+")) {
            errores.add("Nombre científico inválido");
        }
        if (partesAprovechables.isEmpty()) {
            errores.add("Debe seleccionar partes");
        }
        return errores;
    }
}
