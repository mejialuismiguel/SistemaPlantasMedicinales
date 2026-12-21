package modelo.cultivo;

/** Lote con el nombre de su etapa actual, usado en las consultas de cultivo. */
public record LoteEstadoOpcion(int id, String nombre, String codigoEtapa) {
    /** Añade el estado del cultivo para distinguir lotes en los selectores. */
    @Override
    public String toString() {
        return codigoEtapa == null
            ? nombre + " (sin avance)"
            : nombre + " (" + codigoEtapa + ")";
    }
}
