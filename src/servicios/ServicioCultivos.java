package servicios;

import dao.LoteDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import modelo.catalogo.PlantaOpcion;
import modelo.cultivo.LoteFicha;

public class ServicioCultivos {
    private final Connection connection;
    private final LoteDAO loteDAO;

    public ServicioCultivos(Connection connection) {
        this.connection = connection;
        this.loteDAO = new LoteDAO(connection);
    }

    public List<LoteFicha> listarLotes(int agricultorId) throws SQLException {
        return loteDAO.listarPorAgricultor(agricultorId);
    }

    public List<PlantaOpcion> listarPlantas() throws SQLException {
        return loteDAO.listarPlantas();
    }

    public void registrarLote(LoteFicha lote, int agricultorId)
            throws SQLException {
        String nombre = limpiar(lote.nombre());
        if (nombre.length() < 3 || nombre.length() > 50) {
            throw new IllegalArgumentException(
                "Nombre del lote: longitud entre 3 y 50");
        }
        if (agricultorId <= 0) {
            throw new IllegalArgumentException("Agricultor no válido");
        }
        if (lote.plantaId() <= 0) {
            throw new IllegalArgumentException("Seleccione una planta");
        }

        LocalDate fechaSiembra;
        try {
            fechaSiembra = LocalDate.parse(limpiar(lote.fechaSiembra()));
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException(
                "Fecha de siembra inválida: use el formato YYYY-MM-DD");
        }
        if (fechaSiembra.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "La fecha de siembra no puede ser futura");
        }
        if (loteDAO.nombreOcupado(agricultorId, nombre)) {
            throw new IllegalArgumentException(
                "Ya existe un lote con ese nombre para este agricultor");
        }

        LoteFicha normalizado = new LoteFicha(
            0, null, nombre, lote.plantaId(), null, fechaSiembra.toString(), "ACTIVO");
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            if (!loteDAO.existePlanta(normalizado.plantaId())) {
                throw new IllegalArgumentException(
                    "La planta seleccionada ya no existe");
            }
            String codigo = "LS-" + String.format(
                "%03d", loteDAO.siguienteCodigo());
            loteDAO.insertar(normalizado, codigo, agricultorId);
            connection.commit();
        } catch (SQLException | RuntimeException error) {
            connection.rollback();
            throw error;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    private String limpiar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Complete todos los campos");
        }
        return valor.trim();
    }
}
