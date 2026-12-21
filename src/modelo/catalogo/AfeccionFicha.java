package modelo.catalogo;

import java.util.List;

/**
 * Datos completos de una plaga o enfermedad para mostrarla o guardarla.
 * La lista {@code plantas} contiene los identificadores de las plantas asociadas.
 */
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
