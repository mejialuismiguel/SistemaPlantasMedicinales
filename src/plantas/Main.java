package plantas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.List;
import java.io.*;
import javax.crypto.*;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

/** Aplicacion Swing, MVC ligero: los eventos delegan en Servicios y DAO JDBC. */
public class Main extends JFrame {
    static final Path ROOT=Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    static final Path DB=ROOT.resolve("datos/plantas_medicinales.db");
    static Connection cx;
    static int userId; static String role, userName;
    final JTabbedPane tabs=new JTabbedPane();
    public static void main(String[] args){SwingUtilities.invokeLater(()->{
        try {Files.createDirectories(DB.getParent());Files.createDirectories(ROOT.resolve("imagenes/cultivos"));Files.createDirectories(ROOT.resolve("imagenes/diagnosticos"));
            cx=conexion.ConexionSQLite.abrir();
            Schema.init();Auth.seed();if(Auth.login())new Main().setVisible(true);else System.exit(0);
        }catch(Exception e){JOptionPane.showMessageDialog(null,"No se pudo iniciar: "+e.getMessage()+"\nInstale sqlite-jdbc y revise README.md","Error",JOptionPane.ERROR_MESSAGE);e.printStackTrace();}
    });}
    Main(){super("Plantas Medicinales | "+userName+" ("+role+")");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1120,760);setLocationRelativeTo(null);
        JMenuBar menuBar = new JMenuBar();
        JMenu sessionMenu = new JMenu("Sesión");
        JMenuItem changeUser = new JMenuItem("Cambiar de usuario");
        changeUser.addActionListener(e -> cambiarUsuario());
        sessionMenu.add(changeUser);
        menuBar.add(sessionMenu);
        setJMenuBar(menuBar);
        add(tabs);if(!role.equals("AGRICULTOR")){tab("Plantas",this::plantas);tab("Plagas",this::plagas);}
        if(role.equals("AGRICULTOR")){tab("Lotes",this::lotes);tab("Avances",this::avances);tab("Cuidados y cosecha",this::guias);tab("Solicitar diagnóstico",this::solicitar);tab("Mis solicitudes",this::misSolicitudes);}
        if(role.equals("AGRONOMO")){tab("Diagnosticar",this::diagnosticar);}
        tab("Notificaciones",this::notificaciones);
    }
    private void cambiarUsuario() {
        int respuesta = JOptionPane.showConfirmDialog(this,
            "¿Cerrar la sesión actual y volver al inicio de sesión?",
            "Cambiar de usuario", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) return;
        dispose();
        userId = 0;
        role = null;
        userName = null;
        try {
            if (Auth.login()) {
                new Main().setVisible(true);
            } else {
                // La sesión anterior ya está cerrada; terminar sin usuario autenticado.
                if (cx != null && !cx.isClosed()) cx.close();
                System.exit(0);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "No se pudo cambiar de usuario: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    interface Screen {JComponent make() throws Exception;}
    void tab(String title,Screen screen){JPanel holder=new JPanel(new BorderLayout());tabs.addTab(title,holder);int i=tabs.getTabCount()-1;tabs.addChangeListener(e->{if(tabs.getSelectedIndex()==i)reload(holder,screen);});reload(holder,screen);}
    void reload(JPanel holder,Screen screen){holder.removeAll();try{holder.add(screen.make());}catch(Exception e){holder.add(new JLabel("Error: "+e.getMessage()));}holder.revalidate();holder.repaint();}
    static void sql(String q)throws SQLException{try(Statement s=cx.createStatement()){s.execute(q);}}
    static int exec(String q,Object...v)throws SQLException{try(PreparedStatement p=cx.prepareStatement(q)){for(int i=0;i<v.length;i++)p.setObject(i+1,v[i]);return p.executeUpdate();}}
    static List<Object[]> query(String q,Object...v)throws SQLException{List<Object[]> out=new ArrayList<>();try(PreparedStatement p=cx.prepareStatement(q)){for(int i=0;i<v.length;i++)p.setObject(i+1,v[i]);try(ResultSet rs=p.executeQuery()){int n=rs.getMetaData().getColumnCount();while(rs.next()){Object[] row=new Object[n];for(int i=0;i<n;i++)row[i]=rs.getObject(i+1);out.add(row);}}}return out;}
    static Object scalar(String q,Object...v)throws SQLException{List<Object[]> x=query(q,v);return x.isEmpty()?null:x.get(0)[0];}
    static String now(){return LocalDateTime.now().toString();}
    static String str(Object o){return o==null?"":o.toString();}
    static void require(boolean b,String msg){if(!b)throw new IllegalArgumentException(msg);}
    static void message(String s){JOptionPane.showMessageDialog(null,s);}
    static void act(Runnable r){try{r.run();}catch(Exception e){message("Error: "+e.getMessage());}}
    static void dbAction(SQLAction a){try{a.run();message("Operación realizada correctamente");}catch(Exception e){message("No se pudo guardar: "+e.getMessage());}}
    interface SQLAction {void run()throws Exception;}
    static JPanel form(String[] labels,JTextField[] f){JPanel p=new JPanel(new GridLayout(labels.length,2,6,7));for(int i=0;i<labels.length;i++){p.add(new JLabel(labels[i]));p.add(f[i]);}return p;}
    static JTextField[] fields(int n){JTextField[] f=new JTextField[n];for(int i=0;i<n;i++)f[i]=new JTextField(24);return f;}
    static JPanel panel(JComponent center,JButton... buttons){JPanel p=new JPanel(new BorderLayout(8,8));p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));p.add(new JScrollPane(center),BorderLayout.CENTER);JPanel b=new JPanel(new FlowLayout(FlowLayout.LEFT));for(JButton x:buttons)b.add(x);p.add(b,BorderLayout.SOUTH);return p;}
    static JButton button(String text,Runnable run){JButton b=new JButton(text);b.addActionListener(e->act(run));return b;}
    static JTable table(String sql,String...names)throws SQLException{DefaultTableModel m=new DefaultTableModel(names,0){public boolean isCellEditable(int r,int c){return false;}};for(Object[] row:query(sql))m.addRow(row);JTable t=new JTable(m);t.setAutoCreateRowSorter(true);return t;}
    static int selectedId(JTable t){int r=t.getSelectedRow();require(r>=0,"Seleccione una fila");return Integer.parseInt(str(t.getValueAt(r,0)));}
    JComponent plantas(){
        vista.PlantasJFrame panel=new vista.PlantasJFrame();
        new controlador.ControladorPlantas(
            panel, new servicios.ServicioPlantas(cx), userId);
        return panel;
    }
    JComponent plagas(){
        vista.PlagasJFrame panel=new vista.PlagasJFrame();
        new controlador.ControladorAfecciones(
            panel, new servicios.ServicioAfecciones(cx));
        return panel;
    }
    JComponent lotes(){
        vista.LotesJFrame panel=new vista.LotesJFrame();
        new controlador.ControladorLotes(
            panel, new servicios.ServicioCultivos(cx), userId);
        return panel;
    }
    JComponent avances(){
        vista.AvancesJFrame panel=new vista.AvancesJFrame();
        new controlador.ControladorAvances(
            panel, new servicios.ServicioCultivos(cx), userId);
        return panel;
    }
    JComponent guias(){
        vista.GuiasJFrame panel=new vista.GuiasJFrame();
        new controlador.ControladorGuias(
            panel, new servicios.ServicioPlantas(cx),
            new servicios.ServicioCultivos(cx), userId);
        return panel;
    }
    JComponent solicitar(){
        vista.SolicitarDiagnosticoJFrame panel=
            new vista.SolicitarDiagnosticoJFrame();
        new controlador.ControladorSolicitudDiagnostico(
            panel, new servicios.ServicioDiagnosticos(cx), userId);
        return panel;
    }
    JComponent diagnosticar(){
        vista.DiagnosticosJFrame panel=new vista.DiagnosticosJFrame();
        new controlador.ControladorDiagnosticos(
            panel, new servicios.ServicioDiagnosticos(cx), userId);
        return panel;
    }
    JComponent misSolicitudes(){
        vista.MisSolicitudesJFrame panel=new vista.MisSolicitudesJFrame();
        new controlador.ControladorMisSolicitudes(
            panel, new servicios.ServicioDiagnosticos(cx), userId);
        return panel;
    }
    JComponent notificaciones()throws Exception{
        JTable t=table("SELECT ID_NOTIFICACION,TIPO,MENSAJE,FECHA_CREACION,LEIDA FROM NOTIFICACION WHERE ID_USUARIO_DESTINO="+userId+" ORDER BY FECHA_CREACION DESC","ID","Tipo","Mensaje","Fecha","Leída");
        return panel(t,button("Marcar como leída",()->dbAction(()->exec("UPDATE NOTIFICACION SET LEIDA=1,FECHA_LECTURA=? WHERE ID_NOTIFICACION=? AND ID_USUARIO_DESTINO=?",now(),selectedId(t),userId))));
    }
    static class Auth{
        static String hash(char[] pass)throws Exception{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);PBEKeySpec spec=new PBEKeySpec(pass,salt,180000,256);byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return "180000:"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(key);}
        static boolean verify(char[] pass,String saved)throws Exception{String[] parts=saved.split(":");PBEKeySpec spec=new PBEKeySpec(pass,Base64.getDecoder().decode(parts[1]),Integer.parseInt(parts[0]),256);byte[] candidate=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return java.security.MessageDigest.isEqual(candidate,Base64.getDecoder().decode(parts[2]));}
        static void seed()throws Exception{if(((Number)scalar("SELECT COUNT(*) FROM USUARIO")).intValue()>0)return;message("Primera ejecución: configure las contraseñas de los tres usuarios. No se muestran ni se guardan en texto plano.");for(String role:new String[]{"ADMINISTRADOR","AGRONOMO","AGRICULTOR"}){String login=role.toLowerCase();JPasswordField f=new JPasswordField(20);require(JOptionPane.showConfirmDialog(null,f,"Contraseña inicial para "+login,JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION,"Inicialización cancelada");char[] pwd=f.getPassword();require(pwd.length>=8,"Contraseña de al menos 8 caracteres");exec("INSERT INTO USUARIO(NOMBRE,NOMBRE_USUARIO,CLAVE_HASH,ROL) VALUES(?,?,?,?)",role,login,hash(pwd),role);}}
        static boolean login()throws Exception{for(int attempt=0;attempt<5;attempt++){JTextField u=new JTextField(18);JPasswordField p=new JPasswordField(18);JPanel f=new JPanel(new GridLayout(2,2));f.add(new JLabel("Usuario"));f.add(u);f.add(new JLabel("Contraseña"));f.add(p);if(JOptionPane.showConfirmDialog(null,f,"Inicio de sesión",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return false;List<Object[]> rows=query("SELECT ID_USUARIO,CLAVE_HASH,ROL,INTENTOS_FALLIDOS,BLOQUEO_HASTA,ACTIVO FROM USUARIO WHERE NOMBRE_USUARIO=?",u.getText().trim());if(rows.isEmpty()){message("Credenciales inválidas");continue;}Object[] r=rows.get(0);int id=((Number)r[0]).intValue();if(((Number)r[5]).intValue()!=1){message("Usuario inactivo");continue;}String blocked=str(r[4]);if(!blocked.isEmpty()&&LocalDateTime.parse(blocked).isAfter(LocalDateTime.now())){message("Bloqueado hasta "+blocked);continue;}if(verify(p.getPassword(),str(r[1]))){exec("UPDATE USUARIO SET INTENTOS_FALLIDOS=0,BLOQUEO_HASTA=NULL WHERE ID_USUARIO=?",id);userId=id;role=str(r[2]);userName=u.getText().trim();return true;}int failed=((Number)r[3]).intValue()+1;if(failed>=3){exec("UPDATE USUARIO SET INTENTOS_FALLIDOS=0,BLOQUEO_HASTA=? WHERE ID_USUARIO=?",LocalDateTime.now().plusMinutes(5).toString(),id);message("Tres intentos fallidos. Bloqueado cinco minutos.");}else{exec("UPDATE USUARIO SET INTENTOS_FALLIDOS=? WHERE ID_USUARIO=?",failed,id);message("Credenciales inválidas");}}return false;}
    }
}
