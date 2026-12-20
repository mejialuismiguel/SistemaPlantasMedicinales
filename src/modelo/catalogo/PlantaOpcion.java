package modelo.catalogo;

public record PlantaOpcion(int id, String nombreComun) {
    @Override
    public String toString() {
        return id + " - " + nombreComun;
    }
}
