package dao;
import java.sql.*;import java.util.*;

/** Comparte operaciones SQL parametrizadas para evitar repetir JDBC en cada DAO. */
public class BaseDAO {
 protected final Connection connection;
 /** Conserva la conexión que los DAO específicos utilizarán. */
 public BaseDAO(Connection connection){this.connection=connection;}
 /** Ejecuta una escritura y devuelve la cantidad de filas afectadas. */
 public int ejecutar(String sql,Object... args)throws SQLException{
  try(PreparedStatement st=connection.prepareStatement(sql)){for(int i=0;i<args.length;i++)st.setObject(i+1,args[i]);return st.executeUpdate();}
 }
 /** Ejecuta una consulta y transforma cada fila en un mapa por nombre de columna. */
 public List<Map<String,Object>> consultar(String sql,Object...args)throws SQLException{
  List<Map<String,Object>> result=new ArrayList<>();
  try(PreparedStatement st=connection.prepareStatement(sql)){
   for(int i=0;i<args.length;i++)st.setObject(i+1,args[i]);
   try(ResultSet rs=st.executeQuery()){
    ResultSetMetaData md=rs.getMetaData();while(rs.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=md.getColumnCount();i++)row.put(md.getColumnLabel(i),rs.getObject(i));result.add(row);}
   }
  }return result;
 }
}
