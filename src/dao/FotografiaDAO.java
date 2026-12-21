package dao;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

public class FotografiaDAO extends BaseDAO {
    public FotografiaDAO(Connection connection) {
        super(connection);
    }

    public void insertarParaAvance(Path raizImagenes, Path archivo, int avanceId,
            String fechaRegistro) throws SQLException {
        insertar(raizImagenes, archivo, fechaRegistro, avanceId, null, null);
    }

    public void insertarParaSolicitud(Path raizImagenes, Path archivo,
            int solicitudId, String fechaRegistro) throws SQLException {
        insertar(raizImagenes, archivo, fechaRegistro, null, solicitudId, null);
    }

    public void insertarParaEvidencia(Path raizImagenes, Path archivo,
            int evidenciaId, String fechaRegistro) throws SQLException {
        insertar(raizImagenes, archivo, fechaRegistro, null, null, evidenciaId);
    }

    private void insertar(Path raizImagenes, Path archivo, String fechaRegistro,
            Integer avanceId, Integer solicitudId, Integer evidenciaId)
            throws SQLException {
        String nombreArchivo = archivo.getFileName().toString();
        int extensionInicio = nombreArchivo.lastIndexOf('.');
        if (extensionInicio < 0 || extensionInicio == nombreArchivo.length() - 1) {
            throw new IllegalArgumentException("La fotografía no tiene extensión");
        }
        String formato = nombreArchivo.substring(extensionInicio + 1)
            .toUpperCase(Locale.ROOT);
        String rutaRelativa = raizImagenes.relativize(archivo).toString()
            .replace('\\', '/');
        long tamano;
        try {
            tamano = java.nio.file.Files.size(archivo);
        } catch (java.io.IOException error) {
            throw new SQLException("No se pudo leer la fotografía copiada", error);
        }
        ejecutar(
            "INSERT INTO FOTOGRAFIA(NOMBRE_ARCHIVO,RUTA_RELATIVA,FORMATO,"
            + "TAMANO_BYTES,FECHA_REGISTRO,ID_AVANCE,ID_SOLICITUD,"
            + "ID_SOLICITUD_EVIDENCIA) VALUES(?,?,?,?,?,?,?,?)",
            nombreArchivo, rutaRelativa, formato, tamano, fechaRegistro,
            avanceId, solicitudId, evidenciaId);
    }
}
