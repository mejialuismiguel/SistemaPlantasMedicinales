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
    static void len(String s,int a,int b,String field){require(s!=null&&s.trim().length()>=a&&s.trim().length()<=b,field+": longitud entre "+a+" y "+b);}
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
    static String pick(String title,String sql)throws SQLException{List<Object[]> data=query(sql);require(!data.isEmpty(),"No hay registros disponibles");String[] options=new String[data.size()];for(int i=0;i<data.size();i++)options[i]=str(data.get(i)[0])+" | "+str(data.get(i)[1]);String x=(String)JOptionPane.showInputDialog(null,title,title,JOptionPane.QUESTION_MESSAGE,null,options,options[0]);require(x!=null,"Operación cancelada");return x.split(" \\| ")[0];}
    static String prompt(String label){String s=JOptionPane.showInputDialog(null,label);require(s!=null,"Cancelado");return s.trim();}
    static void transaction(SQLAction a)throws Exception{boolean old=cx.getAutoCommit();cx.setAutoCommit(false);try{a.run();cx.commit();}catch(Exception e){cx.rollback();throw e;}finally{cx.setAutoCommit(old);}}
    static void notice(int dest,int request,String type,String text)throws SQLException{exec("INSERT INTO NOTIFICACION(ID_USUARIO_DESTINO,ID_SOLICITUD,TIPO,MENSAJE,FECHA_CREACION) VALUES(?,?,?,?,?)",dest,request,type,text,now());}
    static int farmerForRequest(int id)throws SQLException{return ((Number)scalar("SELECT l.ID_AGRICULTOR FROM SOLICITUD_DIAGNOSTICO s JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE WHERE s.ID_SOLICITUD=?",id)).intValue();}
    static void notifyAgronomists(int req,String type,String msg)throws SQLException{for(Object[] r:query("SELECT ID_USUARIO FROM USUARIO WHERE ROL='AGRONOMO'"))notice(((Number)r[0]).intValue(),req,type,msg);}
    static String code(String prefix,String table,String col)throws SQLException{return prefix+"-"+String.format("%03d",1+((Number)scalar("SELECT COUNT(*) FROM "+table)).intValue());}

    JComponent plantas()throws Exception{
        JTable t=table("SELECT ID_PLANTA,CODIGO,NOMBRE_COMUN,NOMBRE_CIENTIFICO FROM PLANTA_MEDICINAL ORDER BY ID_PLANTA","ID","Código","Común","Científico");
        JButton add=button("Registrar ficha (CU-01)",()->dbAction(()->plantEditor(0)));
        JButton edit=button("Modificar ficha (CU-02)",()->dbAction(()->plantEditor(selectedId(t))));
        JButton refresh=button("Actualizar",()->{tabs.setSelectedIndex(0);});return panel(t,add,edit,refresh);
    }
    void plantEditor(int id)throws Exception{
        String[] labels={"Nombre común","Nombre científico","Partes: HOJA,FLOR,RAIZ,TALLO,FRUTO,SEMILLA","Propiedades medicinales","Riego","Luz solar","Tipo suelo","Época cosecha","Horario cosecha","Técnica corte"};
        JTextField[] f=fields(labels.length);Object[] original=null;
        if(id>0){original=query("SELECT NOMBRE_COMUN,NOMBRE_CIENTIFICO,PROPIEDADES_MEDICINALES,RIEGO,LUZ_SOLAR,TIPO_SUELO,EPOCA_COSECHA,HORARIO_COSECHA,TECNICA_CORTE FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?",id).get(0);String parts="";for(Object[] row:query("SELECT PARTE FROM PLANTA_PARTE WHERE ID_PLANTA=?",id))parts+=(parts.isEmpty()?"":",")+row[0];f[2].setText(parts);for(int i=0;i<9;i++)f[i<2?i:i+1].setText(str(original[i]));}
        if(JOptionPane.showConfirmDialog(this,form(labels,f),id==0?"Registrar planta":"Modificar planta",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;
        for(int i=0;i<f.length;i++){if(i==2)continue;len(f[i].getText(),i==0?3:i==1?3:i==3?10:5,i==0?50:i==1?100:i==3?500:200,labels[i]);}
        require(f[1].getText().trim().matches("(?U)\\p{L}+\\s+\\p{L}+(?:[\\s-]+\\p{L}+)*"),"Nombre científico: formato Género especie");
        Set<String> parts=new LinkedHashSet<>();for(String x:f[2].getText().toUpperCase().split(",")){String z=x.trim();require(Arrays.asList("HOJA","FLOR","RAIZ","TALLO","FRUTO","SEMILLA").contains(z),"Parte inválida: "+z);parts.add(z);}require(!parts.isEmpty(),"Seleccione una parte");
        Object duplicate=scalar("SELECT ID_PLANTA FROM PLANTA_MEDICINAL WHERE NOMBRE_CIENTIFICO=? COLLATE NOCASE AND ID_PLANTA<>?",f[1].getText().trim(),id);
        if(duplicate!=null){if(id==0&&JOptionPane.showConfirmDialog(this,"Planta existente. ¿Modificar ficha existente?","Duplicado",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)plantEditor(((Number)duplicate).intValue());else throw new IllegalArgumentException("Nombre científico duplicado");return;}
        Object[] values={f[0].getText().trim(),f[1].getText().trim(),f[3].getText().trim(),f[4].getText().trim(),f[5].getText().trim(),f[6].getText().trim(),f[7].getText().trim(),f[8].getText().trim(),f[9].getText().trim()};
        if(id>0){boolean changed=!Arrays.equals(original,values);if(!changed){Set<String> old=new HashSet<>();for(Object[] x:query("SELECT PARTE FROM PLANTA_PARTE WHERE ID_PLANTA=?",id))old.add(str(x[0]));changed=!old.equals(parts);}if(!changed){message("No hay cambios para guardar");return;}}
        final int plantId=id;
        transaction(()->{int key=plantId;if(key==0){String c=code("PL","PLANTA_MEDICINAL","ID_PLANTA");exec("INSERT INTO PLANTA_MEDICINAL(CODIGO,NOMBRE_COMUN,NOMBRE_CIENTIFICO,PROPIEDADES_MEDICINALES,RIEGO,LUZ_SOLAR,TIPO_SUELO,EPOCA_COSECHA,HORARIO_COSECHA,TECNICA_CORTE,FECHA_CREACION) VALUES(?,?,?,?,?,?,?,?,?,?,?)",c,values[0],values[1],values[2],values[3],values[4],values[5],values[6],values[7],values[8],now());key=((Number)scalar("SELECT last_insert_rowid()")).intValue();}else{exec("UPDATE PLANTA_MEDICINAL SET NOMBRE_COMUN=?,NOMBRE_CIENTIFICO=?,PROPIEDADES_MEDICINALES=?,RIEGO=?,LUZ_SOLAR=?,TIPO_SUELO=?,EPOCA_COSECHA=?,HORARIO_COSECHA=?,TECNICA_CORTE=?,FECHA_MODIFICACION=?,ID_USUARIO_MODIFICACION=? WHERE ID_PLANTA=?",values[0],values[1],values[2],values[3],values[4],values[5],values[6],values[7],values[8],now(),userId,key);exec("DELETE FROM PLANTA_PARTE WHERE ID_PLANTA=?",key);}for(String x:parts)exec("INSERT INTO PLANTA_PARTE VALUES(?,?)",key,x);});
    }
    JComponent plagas()throws Exception{
        JTable t=table("SELECT ID_AFECCION,CODIGO,NOMBRE,TIPO FROM PLAGA_ENFERMEDAD","ID","Código","Nombre","Tipo");
        return panel(t,button("Registrar plaga/enfermedad (CU-03)",()->dbAction(()->{
            JTextField[] f=fields(4);String[] labels={"Nombre","Tipo: PLAGA o ENFERMEDAD","Síntomas","Tratamiento orgánico"};if(JOptionPane.showConfirmDialog(this,form(labels,f),"Afección",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
            len(f[0].getText(),3,60,"Nombre");len(f[2].getText(),10,500,"Síntomas");len(f[3].getText(),10,500,"Tratamiento");String type=f[1].getText().trim().toUpperCase();require(type.equals("PLAGA")||type.equals("ENFERMEDAD"),"Tipo inválido");
            String plants=prompt("IDs de especies afectadas separados por coma (consulte catálogo)");Set<Integer> ids=new LinkedHashSet<>();for(String s:plants.split(","))ids.add(Integer.parseInt(s.trim()));require(!ids.isEmpty(),"Seleccione especies");
            transaction(()->{for(int pid:ids){require(scalar("SELECT 1 FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?",pid)!=null,"Planta inexistente: "+pid);require(scalar("SELECT 1 FROM PLANTA_AFECCION pa JOIN PLAGA_ENFERMEDAD a ON a.ID_AFECCION=pa.ID_AFECCION WHERE pa.ID_PLANTA=? AND a.NOMBRE=? COLLATE NOCASE",pid,f[0].getText().trim())==null,"Afección duplicada para planta "+pid);}
                Object existing=scalar("SELECT ID_AFECCION FROM PLAGA_ENFERMEDAD WHERE NOMBRE=? COLLATE NOCASE AND TIPO=?",f[0].getText().trim(),type);int aid;if(existing==null){exec("INSERT INTO PLAGA_ENFERMEDAD(CODIGO,NOMBRE,TIPO,SINTOMAS,TRATAMIENTO_SUGERIDO) VALUES(?,?,?,?,?)",code("PE","PLAGA_ENFERMEDAD","ID_AFECCION"),f[0].getText().trim(),type,f[2].getText().trim(),f[3].getText().trim());aid=((Number)scalar("SELECT last_insert_rowid()")).intValue();}else aid=((Number)existing).intValue();for(int pid:ids)exec("INSERT INTO PLANTA_AFECCION VALUES(?,?)",pid,aid);
            });
        })),button("Consultar catálogo (CU-04)",()->act(()->{String filter=prompt("Nombre o parte del nombre");try{List<Object[]> rows=query("SELECT CODIGO,NOMBRE,TIPO,SINTOMAS,TRATAMIENTO_SUGERIDO FROM PLAGA_ENFERMEDAD WHERE NOMBRE LIKE ?", "%"+filter+"%");StringBuilder b=new StringBuilder();for(Object[] r:rows)b.append(Arrays.toString(r)).append("\n");message(b.length()==0?"Sin resultados":b.toString());}catch(Exception ex){throw new RuntimeException(ex);}})));
    }
    JComponent lotes()throws Exception{
        JTable t=table("SELECT l.ID_LOTE,l.CODIGO,l.NOMBRE,p.NOMBRE_COMUN,l.FECHA_SIEMBRA,l.ESTADO FROM LOTE_SIEMBRA l JOIN PLANTA_MEDICINAL p ON p.ID_PLANTA=l.ID_PLANTA WHERE l.ID_AGRICULTOR="+userId,"ID","Código","Lote","Planta","Siembra","Estado");
        return panel(t,button("Registrar lote (CU-05)",()->dbAction(()->{
            String name=prompt("Nombre del lote (3-50)");len(name,3,50,"Lote");int plant=Integer.parseInt(pick("Planta","SELECT ID_PLANTA,NOMBRE_COMUN FROM PLANTA_MEDICINAL"));String date=prompt("Fecha siembra YYYY-MM-DD");require(!LocalDate.parse(date).isAfter(LocalDate.now()),"Fecha futura");exec("INSERT INTO LOTE_SIEMBRA(CODIGO,NOMBRE,ID_AGRICULTOR,ID_PLANTA,FECHA_SIEMBRA) VALUES(?,?,?,?,?)",code("LS","LOTE_SIEMBRA","ID_LOTE"),name,userId,plant,date);
        })));
    }
    JComponent avances()throws Exception{
        JTable t=table("SELECT a.ID_AVANCE,l.NOMBRE,a.FECHA_OBSERVACION,a.ALTURA_PROMEDIO,e.NOMBRE FROM AVANCE_CRECIMIENTO a JOIN LOTE_SIEMBRA l ON l.ID_LOTE=a.ID_LOTE JOIN ETAPA_FENOLOGICA e ON e.ID_ETAPA=a.ID_ETAPA WHERE l.ID_AGRICULTOR="+userId+" ORDER BY a.FECHA_OBSERVACION DESC","ID","Lote","Fecha","Altura cm","Etapa");
        return panel(t,button("Registrar avance (CU-06)",()->dbAction(()->{
            int lot=Integer.parseInt(pick("Lote","SELECT ID_LOTE,NOMBRE FROM LOTE_SIEMBRA WHERE ID_AGRICULTOR="+userId));String date=prompt("Fecha observación YYYY-MM-DD");LocalDate d=LocalDate.parse(date);LocalDate sow=LocalDate.parse(str(scalar("SELECT FECHA_SIEMBRA FROM LOTE_SIEMBRA WHERE ID_LOTE=?",lot)));require(!d.isBefore(sow)&&!d.isAfter(LocalDate.now()),"Fecha fuera del período del lote");double h=Double.parseDouble(prompt("Altura promedio (0.1 a 500 cm)"));require(h>=0.1&&h<=500,"Altura inválida");int stage=Integer.parseInt(pick("Etapa","SELECT ID_ETAPA,NOMBRE FROM ETAPA_FENOLOGICA WHERE ACTIVO=1 ORDER BY ORDEN"));Path file=chooseFile(false);if(file==null)require(JOptionPane.showConfirmDialog(this,"¿Guardar sin fotografía?","Confirmación",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION,"Registro cancelado");
            List<Path> copied=new ArrayList<>();try{transaction(()->{exec("INSERT INTO AVANCE_CRECIMIENTO(ID_LOTE,FECHA_OBSERVACION,ALTURA_PROMEDIO,ID_ETAPA,FECHA_REGISTRO) VALUES(?,?,?,?,?)",lot,date,h,stage,now());int aid=((Number)scalar("SELECT last_insert_rowid()")).intValue();if(file!=null)savePhoto(file,"cultivos/LS-"+lot,aid,null,null,copied);Object latest=scalar("SELECT ID_ETAPA FROM AVANCE_CRECIMIENTO WHERE ID_LOTE=? ORDER BY FECHA_OBSERVACION DESC,FECHA_REGISTRO DESC,ID_AVANCE DESC LIMIT 1",lot);exec("UPDATE LOTE_SIEMBRA SET ID_ETAPA_ACTUAL=? WHERE ID_LOTE=?",latest,lot);});}catch(Exception e){cleanup(copied);throw e;}
        })));
    }
    JComponent guias()throws Exception{
        JPanel p=new JPanel(new BorderLayout());JTextArea area=new JTextArea();area.setEditable(false);p.add(new JScrollPane(area));JButton b=button("Consultar cuidados y guía (CU-07 / CU-08)",()->act(()->{try{
            int plant=Integer.parseInt(pick("Planta","SELECT ID_PLANTA,NOMBRE_COMUN FROM PLANTA_MEDICINAL"));Object[] r=query("SELECT NOMBRE_COMUN,RIEGO,LUZ_SOLAR,TIPO_SUELO,EPOCA_COSECHA,HORARIO_COSECHA,TECNICA_CORTE FROM PLANTA_MEDICINAL WHERE ID_PLANTA=?",plant).get(0);
            String text="Planta: "+r[0]+"\nRiego: "+r[1]+"\nLuz: "+r[2]+"\nSuelo: "+r[3]+"\nÉpoca: "+r[4]+"\nHorario: "+r[5]+"\nTécnica: "+r[6];
            List<Object[]> lots=query("SELECT l.NOMBRE,e.CODIGO FROM LOTE_SIEMBRA l LEFT JOIN ETAPA_FENOLOGICA e ON e.ID_ETAPA=l.ID_ETAPA_ACTUAL WHERE l.ID_PLANTA=? AND l.ID_AGRICULTOR=?",plant,userId);
            if(!lots.isEmpty()&&!"COSECHA".equals(str(lots.get(0)[1])))text+="\n\nEl cultivo está en fase temprana (si se consulta el lote "+lots.get(0)[0]+").";
            area.setText(text);
        }catch(Exception ex){throw new RuntimeException(ex);}}));p.add(b,BorderLayout.SOUTH);return p;
    }
    JComponent solicitar()throws Exception{
        JTextArea info=new JTextArea("CU-09: seleccione lote, describa síntomas y adjunte 1-5 fotografías.");info.setEditable(false);
        return panel(info,button("Enviar solicitud (CU-09)",()->dbAction(()->{
            int lot=Integer.parseInt(pick("Lote","SELECT ID_LOTE,NOMBRE FROM LOTE_SIEMBRA WHERE ID_AGRICULTOR="+userId));require(scalar("SELECT 1 FROM SOLICITUD_DIAGNOSTICO WHERE ID_LOTE=? AND ESTADO='PENDIENTE'",lot)==null,"Ya existe una solicitud pendiente");String symptoms=prompt("Síntomas observados (10-500)");len(symptoms,10,500,"Síntomas");List<Path> photos=chooseFiles();require(photos.size()>=1&&photos.size()<=5,"Adjunte entre 1 y 5 fotografías");List<Path> copied=new ArrayList<>();try{transaction(()->{exec("INSERT INTO SOLICITUD_DIAGNOSTICO(CODIGO,ID_LOTE,DESCRIPCION_SINTOMAS,FECHA_SOLICITUD,ESTADO) VALUES(?,?,?,?,'PENDIENTE')",code("SD","SOLICITUD_DIAGNOSTICO","ID_SOLICITUD"),lot,symptoms,now());int req=((Number)scalar("SELECT last_insert_rowid()")).intValue();for(Path photo:photos)savePhoto(photo,"diagnosticos/SD-"+req,null,req,null,copied);notifyAgronomists(req,"NUEVA_SOLICITUD","Nueva solicitud SD-"+req);});}catch(Exception ex){cleanup(copied);throw ex;}
        })));
    }
    JComponent diagnosticar()throws Exception{
        JTable t=table("SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.FECHA_SOLICITUD,s.ESTADO FROM SOLICITUD_DIAGNOSTICO s JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE WHERE s.ESTADO='PENDIENTE' ORDER BY s.FECHA_SOLICITUD","ID","Solicitud","Lote","Fecha","Estado");
        return panel(t,button("Evaluar y emitir (CU-10)",()->dbAction(()->{
            int req=selectedId(t);Object[] r=query("SELECT s.DESCRIPCION_SINTOMAS,l.ID_PLANTA,l.NOMBRE FROM SOLICITUD_DIAGNOSTICO s JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE WHERE s.ID_SOLICITUD=?",req).get(0);int plant=((Number)r[1]).intValue();message("Lote: "+r[2]+"\nSíntomas: "+r[0]+"\nFotografías: "+query("SELECT RUTA_RELATIVA FROM FOTOGRAFIA WHERE ID_SOLICITUD=?",req).size()+" (ver en carpeta imagenes)");
            int aff=Integer.parseInt(pick("Afección para especie (CU-04)","SELECT a.ID_AFECCION,a.NOMBRE FROM PLAGA_ENFERMEDAD a JOIN PLANTA_AFECCION pa ON pa.ID_AFECCION=a.ID_AFECCION WHERE pa.ID_PLANTA="+plant));String desc=prompt("Diagnóstico (10-1000)");String treatment=prompt("Tratamiento (10-1000)");len(desc,10,1000,"Diagnóstico");len(treatment,10,1000,"Tratamiento");transaction(()->{require("PENDIENTE".equals(scalar("SELECT ESTADO FROM SOLICITUD_DIAGNOSTICO WHERE ID_SOLICITUD=?",req)),"Solicitud ya atendida");require(scalar("SELECT 1 FROM DIAGNOSTICO WHERE ID_SOLICITUD=?",req)==null,"Diagnóstico existente");exec("INSERT INTO DIAGNOSTICO(ID_SOLICITUD,ID_AGRONOMO,ID_AFECCION,DESCRIPCION_DIAGNOSTICO,TRATAMIENTO,FECHA_DIAGNOSTICO) VALUES(?,?,?,?,?,?)",req,userId,aff,desc,treatment,now());exec("UPDATE SOLICITUD_DIAGNOSTICO SET ESTADO='DIAGNOSTICADA' WHERE ID_SOLICITUD=?",req);notice(farmerForRequest(req),req,"DIAGNOSTICADA","Diagnóstico disponible para SD-"+req);});
        })),button("Solicitar más evidencia (CU-11)",()->dbAction(()->{
            int req=selectedId(t);String note=prompt("Nota para el agricultor (10-300)");len(note,10,300,"Nota");transaction(()->{require("PENDIENTE".equals(scalar("SELECT ESTADO FROM SOLICITUD_DIAGNOSTICO WHERE ID_SOLICITUD=?",req)),"Solicitud no pendiente");exec("INSERT INTO SOLICITUD_EVIDENCIA(ID_SOLICITUD,ID_AGRONOMO,NOTA,FECHA_SOLICITUD) VALUES(?,?,?,?)",req,userId,note,now());exec("UPDATE SOLICITUD_DIAGNOSTICO SET ESTADO='REQUIERE_INFORMACION' WHERE ID_SOLICITUD=?",req);notice(farmerForRequest(req),req,"REQUIERE_INFORMACION",note);});
        })));
    }
    JComponent misSolicitudes()throws Exception{
        JTable t=table("SELECT s.ID_SOLICITUD,s.CODIGO,l.NOMBRE,s.ESTADO,s.FECHA_SOLICITUD FROM SOLICITUD_DIAGNOSTICO s JOIN LOTE_SIEMBRA l ON l.ID_LOTE=s.ID_LOTE WHERE l.ID_AGRICULTOR="+userId+" ORDER BY s.FECHA_SOLICITUD DESC","ID","Solicitud","Lote","Estado","Fecha");
        return panel(t,button("Ver estado / resultado (CU-12)",()->act(()->{try{int req=selectedId(t);String state=str(scalar("SELECT ESTADO FROM SOLICITUD_DIAGNOSTICO WHERE ID_SOLICITUD=?",req));if(state.equals("DIAGNOSTICADA")){Object[] d=query("SELECT a.NOMBRE,d.DESCRIPCION_DIAGNOSTICO,d.TRATAMIENTO,d.FECHA_DIAGNOSTICO FROM DIAGNOSTICO d JOIN PLAGA_ENFERMEDAD a ON a.ID_AFECCION=d.ID_AFECCION WHERE d.ID_SOLICITUD=?",req).get(0);message("Afección: "+d[0]+"\nDiagnóstico: "+d[1]+"\nTratamiento: "+d[2]+"\nFecha: "+d[3]);}else if(state.equals("REQUIERE_INFORMACION")){message("Se requiere evidencia adicional. Use el botón Responder evidencia.");}else message("Su solicitud está en revisión");}catch(Exception ex){throw new RuntimeException(ex);}})),button("Responder evidencia (CU-12)",()->dbAction(()->{
            int req=selectedId(t);require(farmerForRequest(req)==userId,"No autorizado");require("REQUIERE_INFORMACION".equals(scalar("SELECT ESTADO FROM SOLICITUD_DIAGNOSTICO WHERE ID_SOLICITUD=?",req)),"La solicitud no requiere información");List<Object[]> asks=query("SELECT ID_SOLICITUD_EVIDENCIA,NOTA FROM SOLICITUD_EVIDENCIA WHERE ID_SOLICITUD=? AND FECHA_RESPUESTA IS NULL ORDER BY ID_SOLICITUD_EVIDENCIA DESC LIMIT 1",req);require(!asks.isEmpty(),"Petición ya respondida");int ev=((Number)asks.get(0)[0]).intValue();message("Nota del agrónomo: "+asks.get(0)[1]);String comment=prompt("Comentario opcional (puede dejar vacío)");List<Path> photos=chooseFiles();require(photos.size()>=1&&photos.size()<=5,"Adjunte 1-5 fotografías");List<Path> copied=new ArrayList<>();try{transaction(()->{require(scalar("SELECT FECHA_RESPUESTA FROM SOLICITUD_EVIDENCIA WHERE ID_SOLICITUD_EVIDENCIA=?",ev)==null,"Ya respondida");for(Path photo:photos)savePhoto(photo,"diagnosticos/SD-"+req+"/adicional-"+ev,null,null,ev,copied);exec("UPDATE SOLICITUD_EVIDENCIA SET FECHA_RESPUESTA=?,COMENTARIO_RESPUESTA=? WHERE ID_SOLICITUD_EVIDENCIA=? AND FECHA_RESPUESTA IS NULL",now(),comment.isEmpty()?null:comment,ev);exec("UPDATE SOLICITUD_DIAGNOSTICO SET ESTADO='PENDIENTE' WHERE ID_SOLICITUD=?",req);notifyAgronomists(req,"EVIDENCIA_RECIBIDA","Evidencia adicional recibida SD-"+req);});}catch(Exception ex){cleanup(copied);throw ex;}
        })));
    }
    JComponent notificaciones()throws Exception{
        JTable t=table("SELECT ID_NOTIFICACION,TIPO,MENSAJE,FECHA_CREACION,LEIDA FROM NOTIFICACION WHERE ID_USUARIO_DESTINO="+userId+" ORDER BY FECHA_CREACION DESC","ID","Tipo","Mensaje","Fecha","Leída");
        return panel(t,button("Marcar como leída",()->dbAction(()->exec("UPDATE NOTIFICACION SET LEIDA=1,FECHA_LECTURA=? WHERE ID_NOTIFICACION=? AND ID_USUARIO_DESTINO=?",now(),selectedId(t),userId))));
    }
    static Path chooseFile(boolean required){JFileChooser c=new JFileChooser();if(c.showOpenDialog(null)!=JFileChooser.APPROVE_OPTION){if(required)throw new IllegalArgumentException("Seleccione fotografía");return null;}return c.getSelectedFile().toPath();}
    static List<Path> chooseFiles(){JFileChooser c=new JFileChooser();c.setMultiSelectionEnabled(true);if(c.showOpenDialog(null)!=JFileChooser.APPROVE_OPTION)return List.of();return Arrays.stream(c.getSelectedFiles()).map(File::toPath).toList();}
    static void savePhoto(Path file,String sub,Integer advance,Integer req,Integer evidence,List<Path> copied)throws Exception{
        String ext=str(file.getFileName()).replaceAll("^.*\\.","").toUpperCase();require(Arrays.asList("JPG","JPEG","PNG").contains(ext),"Formato de imagen inválido");long size=Files.size(file);require(size>0&&size<=5242880,"Imagen supera 5 MB o está vacía");
        Path dir=ROOT.resolve("imagenes").resolve(sub);Files.createDirectories(dir);Path dest=dir.resolve(UUID.randomUUID()+"."+ext.toLowerCase());Files.copy(file,dest);copied.add(dest);String relative=ROOT.resolve("imagenes").relativize(dest).toString().replace('\\','/');exec("INSERT INTO FOTOGRAFIA(NOMBRE_ARCHIVO,RUTA_RELATIVA,FORMATO,TAMANO_BYTES,FECHA_REGISTRO,ID_AVANCE,ID_SOLICITUD,ID_SOLICITUD_EVIDENCIA) VALUES(?,?,?,?,?,?,?,?)",dest.getFileName().toString(),relative,ext,size,now(),advance,req,evidence);
    }
    static void cleanup(List<Path> copied){for(Path p:copied)try{Files.deleteIfExists(p);}catch(IOException ignored){}}

    static class Auth{
        static String hash(char[] pass)throws Exception{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);PBEKeySpec spec=new PBEKeySpec(pass,salt,180000,256);byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return "180000:"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(key);}
        static boolean verify(char[] pass,String saved)throws Exception{String[] parts=saved.split(":");PBEKeySpec spec=new PBEKeySpec(pass,Base64.getDecoder().decode(parts[1]),Integer.parseInt(parts[0]),256);byte[] candidate=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return java.security.MessageDigest.isEqual(candidate,Base64.getDecoder().decode(parts[2]));}
        static void seed()throws Exception{if(((Number)scalar("SELECT COUNT(*) FROM USUARIO")).intValue()>0)return;message("Primera ejecución: configure las contraseñas de los tres usuarios. No se muestran ni se guardan en texto plano.");for(String role:new String[]{"ADMINISTRADOR","AGRONOMO","AGRICULTOR"}){String login=role.toLowerCase();JPasswordField f=new JPasswordField(20);require(JOptionPane.showConfirmDialog(null,f,"Contraseña inicial para "+login,JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION,"Inicialización cancelada");char[] pwd=f.getPassword();require(pwd.length>=8,"Contraseña de al menos 8 caracteres");exec("INSERT INTO USUARIO(NOMBRE,NOMBRE_USUARIO,CLAVE_HASH,ROL) VALUES(?,?,?,?)",role,login,hash(pwd),role);}}
        static boolean login()throws Exception{for(int attempt=0;attempt<5;attempt++){JTextField u=new JTextField(18);JPasswordField p=new JPasswordField(18);JPanel f=new JPanel(new GridLayout(2,2));f.add(new JLabel("Usuario"));f.add(u);f.add(new JLabel("Contraseña"));f.add(p);if(JOptionPane.showConfirmDialog(null,f,"Inicio de sesión",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return false;List<Object[]> rows=query("SELECT ID_USUARIO,CLAVE_HASH,ROL,INTENTOS_FALLIDOS,BLOQUEO_HASTA,ACTIVO FROM USUARIO WHERE NOMBRE_USUARIO=?",u.getText().trim());if(rows.isEmpty()){message("Credenciales inválidas");continue;}Object[] r=rows.get(0);int id=((Number)r[0]).intValue();if(((Number)r[5]).intValue()!=1){message("Usuario inactivo");continue;}String blocked=str(r[4]);if(!blocked.isEmpty()&&LocalDateTime.parse(blocked).isAfter(LocalDateTime.now())){message("Bloqueado hasta "+blocked);continue;}if(verify(p.getPassword(),str(r[1]))){exec("UPDATE USUARIO SET INTENTOS_FALLIDOS=0,BLOQUEO_HASTA=NULL WHERE ID_USUARIO=?",id);userId=id;role=str(r[2]);userName=u.getText().trim();return true;}int failed=((Number)r[3]).intValue()+1;if(failed>=3){exec("UPDATE USUARIO SET INTENTOS_FALLIDOS=0,BLOQUEO_HASTA=? WHERE ID_USUARIO=?",LocalDateTime.now().plusMinutes(5).toString(),id);message("Tres intentos fallidos. Bloqueado cinco minutos.");}else{exec("UPDATE USUARIO SET INTENTOS_FALLIDOS=? WHERE ID_USUARIO=?",failed,id);message("Credenciales inválidas");}}return false;}
    }
}
