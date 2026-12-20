package modelo.cultivo;

public record AvanceFicha(
    int id,
    String nombreLote,
    String fechaObservacion,
    double alturaPromedio,
    String nombreEtapa
) {
}
