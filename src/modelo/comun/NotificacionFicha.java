package modelo.comun;

/** Información de una notificación que puede mostrarse en la bandeja del usuario. */
public record NotificacionFicha(
    int id,
    String tipo,
    String mensaje,
    String fechaCreacion,
    boolean leida
) {
}
