package modelo.catalogo;

/** Identificador y nombre corto de una planta para un selector de la interfaz. */
public record PlantaOpcion(int id, String nombreComun) {
    /** Muestra un nombre reconocible junto al identificador de la planta. */
    @Override
    public String toString() {
        return id + " - " + nombreComun;
    }
}
