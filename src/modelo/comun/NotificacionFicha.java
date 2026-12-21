package modelo.comun;

public record NotificacionFicha(
    int id,
    String tipo,
    String mensaje,
    String fechaCreacion,
    boolean leida
) {
}
