package modelo.catalogo;

/** Opción breve de afección que se muestra en selectores de la interfaz. */
public record AfeccionOpcion(int id, String nombre, String tipo) {
    /** Presenta la afección con su tipo en las listas desplegables. */
    @Override
    public String toString() {
        return nombre + " (" + tipo + ")";
    }
}
