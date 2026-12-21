package servicios;
import java.nio.file.*;import java.util.*;

/** Valida y copia las fotografías a las carpetas locales del sistema. */
public class ServicioFotografias {
 private final Path base;
 /** Define la carpeta raíz para no dispersar archivos en ubicaciones arbitrarias. */
 public ServicioFotografias(Path base){this.base=base;}
 /** Comprueba formato, tamaño y ruta antes de guardar una copia con nombre único. */
 public Path copiar(Path origen,String subdirectorio)throws Exception{
  String extension=origen.getFileName().toString().replaceAll("^.*\\.","").toLowerCase(Locale.ROOT);
  if(!List.of("jpg","jpeg","png").contains(extension))throw new IllegalArgumentException("Formato inválido");
  long size=Files.size(origen);if(size<=0||size>5242880)throw new IllegalArgumentException("Máximo 5 MB");
  Path destinoDir=base.resolve(subdirectorio).normalize();if(!destinoDir.startsWith(base.normalize()))throw new IllegalArgumentException("Ruta inválida");
  Files.createDirectories(destinoDir);return Files.copy(origen,destinoDir.resolve(UUID.randomUUID()+"."+extension));
 }
}
