package modelo.cultivo;

public record LoteFicha(
    int id,
    String codigo,
    String nombre,
    int plantaId,
    String nombrePlanta,
    String fechaSiembra,
    String estado
) {
    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + fechaSiembra + ")";
    }
}
