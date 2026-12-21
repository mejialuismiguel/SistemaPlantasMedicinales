package modelo.catalogo;

public record AfeccionOpcion(int id, String nombre, String tipo) {
    @Override
    public String toString() {
        return nombre + " (" + tipo + ")";
    }
}
