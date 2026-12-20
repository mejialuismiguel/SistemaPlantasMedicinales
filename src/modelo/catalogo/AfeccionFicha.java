package modelo.catalogo;

import java.util.List;

public record AfeccionFicha(
    int id,
    String codigo,
    String nombre,
    String tipo,
    String sintomas,
    String tratamiento,
    List<Integer> plantas
) {
    public AfeccionFicha {
        plantas = List.copyOf(plantas);
    }
}
