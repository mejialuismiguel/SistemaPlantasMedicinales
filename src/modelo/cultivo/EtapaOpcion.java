package modelo.cultivo;

public record EtapaOpcion(int id, String nombre, int orden) {
    @Override
    public String toString() {
        return nombre;
    }
}
