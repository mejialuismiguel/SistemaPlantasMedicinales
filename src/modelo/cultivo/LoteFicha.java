package modelo.cultivo;

/** Datos de un lote con su planta y etapa, listos para mostrarse o seleccionarse. */
public record LoteFicha(
    int id,
    String codigo,
    String nombre,
    int plantaId,
    String nombrePlanta,
    String fechaSiembra,
    String estado
) {
    /** Muestra código, nombre y fecha para identificar el lote en un selector. */
    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + fechaSiembra + ")";
    }
}
