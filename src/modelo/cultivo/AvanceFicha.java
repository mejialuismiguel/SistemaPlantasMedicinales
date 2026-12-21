package modelo.cultivo;

/** Datos de un avance de cultivo preparados para mostrarse en una tabla. */
public record AvanceFicha(
    int id,
    String nombreLote,
    String fechaObservacion,
    double alturaPromedio,
    String nombreEtapa
) {
}
