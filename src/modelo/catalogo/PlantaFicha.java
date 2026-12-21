package modelo.catalogo;

import java.util.List;

/**
 * Ficha de lectura y edición de una planta, incluida su información de cultivo.
 * {@code partes} indica qué partes de la planta pueden aprovecharse.
 */
public record PlantaFicha(
    int id,
    String codigo,
    String nombreComun,
    String nombreCientifico,
    String propiedadesMedicinales,
    String riego,
    String luzSolar,
    String tipoSuelo,
    String epocaCosecha,
    String horarioCosecha,
    String tecnicaCorte,
    List<String> partes
) {
    public PlantaFicha {
        partes = List.copyOf(partes);
    }
}
