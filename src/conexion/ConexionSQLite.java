package conexion;
import java.sql.*;import java.nio.file.*;

/** Abre la base local y habilita las claves foráneas que protegen sus relaciones. */
public final class ConexionSQLite {
 private ConexionSQLite(){}
 /** Crea la carpeta de datos si hace falta y devuelve una conexión lista para usar. */
 public static Connection abrir() throws Exception {
  Path base=Paths.get(System.getProperty("user.dir"),"datos","plantas_medicinales.db");
  Files.createDirectories(base.getParent());Class.forName("org.sqlite.JDBC");
  Connection c=DriverManager.getConnection("jdbc:sqlite:"+base.toAbsolutePath());
  try(Statement s=c.createStatement()){s.execute("PRAGMA foreign_keys=ON");}
  return c;
 }
}
