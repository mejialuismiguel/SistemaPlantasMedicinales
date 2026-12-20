package servicios;
import dao.SolicitudDiagnosticoDAO;import java.sql.*;
public class ServicioDiagnosticos {
 private final SolicitudDiagnosticoDAO dao;
 public ServicioDiagnosticos(Connection c){dao=new SolicitudDiagnosticoDAO(c);}
 public boolean existeSolicitudPendiente(int lote)throws SQLException{return !dao.consultar("SELECT ID_SOLICITUD FROM SOLICITUD_DIAGNOSTICO WHERE ID_LOTE=? AND ESTADO='PENDIENTE'",lote).isEmpty();}
 public boolean evidenciaYaRespondida(int id)throws SQLException{return !dao.consultar("SELECT 1 FROM SOLICITUD_EVIDENCIA WHERE ID_SOLICITUD_EVIDENCIA=? AND FECHA_RESPUESTA IS NOT NULL",id).isEmpty();}
}
