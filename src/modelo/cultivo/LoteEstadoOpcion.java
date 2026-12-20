package modelo.cultivo;

public record LoteEstadoOpcion(int id, String nombre, String codigoEtapa) {
    @Override
    public String toString() {
        return codigoEtapa == null
            ? nombre + " (sin avance)"
            : nombre + " (" + codigoEtapa + ")";
    }
}
