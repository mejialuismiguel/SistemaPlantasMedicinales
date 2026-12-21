package conexion;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/** Abre la base local y habilita las claves foráneas que protegen sus relaciones. */
public final class ConexionSQLite {
    private ConexionSQLite() {
    }

    /** Crea la carpeta de datos si hace falta y devuelve una conexión lista para usar. */
    public static Connection abrir() throws Exception {
        // La ruta parte de la carpeta desde donde se ejecuta la aplicación.
        Path base = Paths.get(
            System.getProperty("user.dir"), "datos", "plantas_medicinales.db");
        Files.createDirectories(base.getParent());

        // Registra el controlador SQLite que viene en el classpath de la aplicación.
        Class.forName("org.sqlite.JDBC");
        Connection conexion = DriverManager.getConnection(
            "jdbc:sqlite:" + base.toAbsolutePath());

        // SQLite desactiva por defecto las claves foráneas para cada conexión.
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys=ON");
        }
        return conexion;
    }
}
