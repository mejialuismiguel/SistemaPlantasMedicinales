package modelo.catalogo;

import java.util.List;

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
