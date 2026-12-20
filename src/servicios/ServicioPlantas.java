package servicios;
import dao.PlantaDAO;import java.sql.*;import java.util.*;
public class ServicioPlantas {
 private final PlantaDAO dao;
 public ServicioPlantas(Connection c){dao=new PlantaDAO(c);}
 public boolean existeNombreCientifico(String nombre,int id)throws SQLException{
  return !dao.consultar("SELECT ID_PLANTA FROM PLANTA_MEDICINAL WHERE NOMBRE_CIENTIFICO=? COLLATE NOCASE AND ID_PLANTA<>?",nombre,id).isEmpty();
 }
 public boolean existenCambios(Map<String,Object> antes,Map<String,Object> despues){return !Objects.equals(antes,despues);}
}
