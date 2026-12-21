package modelo.cultivo;

/** Etapa activa y su orden, presentada en el selector de avances. */
public record EtapaOpcion(int id, String nombre, int orden) {
    /** Usa el nombre legible de la etapa en la lista desplegable. */
    @Override
    public String toString() {
        return nombre;
    }
}
