package plantas;

import javax.swing.*;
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
import vista.ContrasenaInicialJPanel;
import vista.InicioSesionJPanel;

/**
 * Punto de entrada y ventana principal de la aplicación.
 * Prepara los datos locales, autentica al usuario y muestra las funciones
 * permitidas para su rol; los controladores enlazan las vistas con los servicios.
 */
public class Main extends JFrame {
    static final Path ROOT=Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    static final Path DB=ROOT.resolve("datos/plantas_medicinales.db");
    static Connection cx;
    static int userId; static String role, userName;
    /** Inicializa almacenamiento y muestra la ventana dentro del hilo de Swing. */
    public static void main(String[] args){SwingUtilities.invokeLater(()->{
        try {Files.createDirectories(DB.getParent());Files.createDirectories(ROOT.resolve("imagenes/cultivos"));Files.createDirectories(ROOT.resolve("imagenes/diagnosticos"));
            cx=conexion.ConexionSQLite.abrir();
            Schema.init();Auth.seed();if(Auth.login())new Main().setVisible(true);else System.exit(0);
        }catch(Exception e){JOptionPane.showMessageDialog(null,"No se pudo iniciar: "+e.getMessage()+"\nInstale sqlite-jdbc y revise README.md","Error",JOptionPane.ERROR_MESSAGE);e.printStackTrace();}
    });}
    /** Inicializa los componentes declarados en Main.form. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        tabs = new javax.swing.JTabbedPane();
        panelPlantas = new javax.swing.JPanel();
        panelPlagas = new javax.swing.JPanel();
        panelLotes = new javax.swing.JPanel();
        panelAvances = new javax.swing.JPanel();
        panelGuias = new javax.swing.JPanel();
        panelSolicitar = new javax.swing.JPanel();
        panelMisSolicitudes = new javax.swing.JPanel();
        panelDiagnosticar = new javax.swing.JPanel();
        panelNotificaciones = new javax.swing.JPanel();
        panelAcciones = new javax.swing.JPanel();
        cambiarUsuario = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new java.awt.BorderLayout());

        panelPlantas.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Plantas", panelPlantas);
        panelPlagas.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Plagas", panelPlagas);
        panelLotes.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Lotes", panelLotes);
        panelAvances.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Avances", panelAvances);
        panelGuias.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Cuidados y cosecha", panelGuias);
        panelSolicitar.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Solicitar diagnóstico", panelSolicitar);
        panelMisSolicitudes.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Mis solicitudes", panelMisSolicitudes);
        panelDiagnosticar.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Diagnosticar", panelDiagnosticar);
        panelNotificaciones.setLayout(new java.awt.BorderLayout());
        tabs.addTab("Notificaciones", panelNotificaciones);
        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);

        panelAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        cambiarUsuario.setText("Cambiar de usuario");
        panelAcciones.add(cambiarUsuario);
        getContentPane().add(panelAcciones, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cambiarUsuario;
    private javax.swing.JPanel panelAcciones;
    private javax.swing.JPanel panelAvances;
    private javax.swing.JPanel panelDiagnosticar;
    private javax.swing.JPanel panelGuias;
    private javax.swing.JPanel panelLotes;
    private javax.swing.JPanel panelMisSolicitudes;
    private javax.swing.JPanel panelNotificaciones;
    private javax.swing.JPanel panelPlagas;
    private javax.swing.JPanel panelPlantas;
    private javax.swing.JPanel panelSolicitar;
    private javax.swing.JTabbedPane tabs;
    // End of variables declaration//GEN-END:variables

    /**
     * Inicializa la ventana diseñada en Main.form y conecta las pestañas
     * permitidas para el rol autenticado.
     */
    Main(){
        initComponents();
        setTitle("Plantas Medicinales | "+userName+" ("+role+")");
        setSize(1120,760);
        setLocationRelativeTo(null);
        cambiarUsuario.addActionListener(e -> cambiarUsuario());
        configurarPestanasPorRol();
        if(!role.equals("AGRICULTOR")){tab("Plantas",this::plantas);tab("Plagas",this::plagas);}
        if(role.equals("AGRICULTOR")){tab("Lotes",this::lotes);tab("Avances",this::avances);tab("Cuidados y cosecha",this::guias);tab("Solicitar diagnóstico",this::solicitar);tab("Mis solicitudes",this::misSolicitudes);}
        if(role.equals("AGRONOMO")){tab("Diagnosticar",this::diagnosticar);}
        if(role.equals("AGRONOMO")||role.equals("AGRICULTOR")){
            tab("Notificaciones",this::notificaciones);
        }
    }
    /** Conserva en la vista solo las pestañas permitidas para el rol autenticado. */
    private void configurarPestanasPorRol() {
        Set<String> permitidas = new HashSet<>();
        if (role.equals("AGRICULTOR")) {
            permitidas.addAll(Arrays.asList(
                "Lotes", "Avances", "Cuidados y cosecha",
                "Solicitar diagnóstico", "Mis solicitudes", "Notificaciones"));
        } else {
            permitidas.addAll(Arrays.asList("Plantas", "Plagas"));
            if (role.equals("AGRONOMO")) {
                permitidas.addAll(Arrays.asList("Diagnosticar", "Notificaciones"));
            }
        }
        for (int i = tabs.getTabCount() - 1; i >= 0; i--) {
            if (!permitidas.contains(tabs.getTitleAt(i))) {
                tabs.removeTabAt(i);
            }
        }
    }
    /** Cierra la sesión actual antes de pedir credenciales para otra cuenta. */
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
    /** Fábrica de contenido para una pestaña ya declarada en el formulario visual. */
    interface Screen {JComponent make() throws Exception;}
    /** Conecta una vista con el contenedor de su pestaña diseñado en Main.form. */
    void tab(String title,Screen screen){
        int index = -1;
        for (int i = 0; i < tabs.getTabCount(); i++) {
            if (tabs.getTitleAt(i).equals(title)) {
                index = i;
                break;
            }
        }
        require(index >= 0, "No existe la pestaña diseñada: " + title);
        JPanel holder = (JPanel) tabs.getComponentAt(index);
        int selectedIndex = index;
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == selectedIndex) {
                reload(holder, screen);
            }
        });
        reload(holder,screen);
    }
    /** Vuelve a crear una pantalla para reflejar los datos actuales. */
    void reload(JPanel holder,Screen screen){holder.removeAll();try{holder.add(screen.make());}catch(Exception e){JOptionPane.showMessageDialog(this,"No se pudo cargar la pantalla: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);e.printStackTrace();}holder.revalidate();holder.repaint();}
    /** Ejecuta una instrucción SQL que no devuelve filas. */
    static void sql(String q)throws SQLException{try(Statement s=cx.createStatement()){s.execute(q);}}
    /** Ejecuta una escritura con parámetros y devuelve las filas afectadas. */
    static int exec(String q,Object...v)throws SQLException{try(PreparedStatement p=cx.prepareStatement(q)){for(int i=0;i<v.length;i++)p.setObject(i+1,v[i]);return p.executeUpdate();}}
    /** Ejecuta una consulta parametrizada y devuelve cada fila como valores. */
    static List<Object[]> query(String q,Object...v)throws SQLException{List<Object[]> out=new ArrayList<>();try(PreparedStatement p=cx.prepareStatement(q)){for(int i=0;i<v.length;i++)p.setObject(i+1,v[i]);try(ResultSet rs=p.executeQuery()){int n=rs.getMetaData().getColumnCount();while(rs.next()){Object[] row=new Object[n];for(int i=0;i<n;i++)row[i]=rs.getObject(i+1);out.add(row);}}}return out;}
    /** Devuelve la primera columna de la primera fila, por ejemplo un conteo. */
    static Object scalar(String q,Object...v)throws SQLException{List<Object[]> x=query(q,v);return x.isEmpty()?null:x.get(0)[0];}
    /** Genera la fecha y hora actual para registros de auditoría. */
    static String now(){return LocalDateTime.now().toString();}
    /** Convierte valores SQL nulos a texto vacío para su presentación. */
    static String str(Object o){return o==null?"":o.toString();}
    /** Detiene una operación cuando una condición de negocio no se cumple. */
    static void require(boolean b,String msg){if(!b)throw new IllegalArgumentException(msg);}
    /** Muestra un aviso sencillo al usuario. */
    static void message(String s){JOptionPane.showMessageDialog(null,s);}
    /** Ejecuta una acción de interfaz y convierte sus errores en avisos. */
    static void act(Runnable r){try{r.run();}catch(Exception e){message("Error: "+e.getMessage());}}
    /** Ejecuta una escritura antigua y comunica éxito o error. */
    static void dbAction(SQLAction a){try{a.run();message("Operación realizada correctamente");}catch(Exception e){message("No se pudo guardar: "+e.getMessage());}}
    /** Operación SQL que puede fallar y se ejecuta desde la interfaz. */
    interface SQLAction {void run()throws Exception;}
    /** Devuelve el ID de la fila seleccionada o informa que falta selección. */
    static int selectedId(JTable t){int r=t.getSelectedRow();require(r>=0,"Seleccione una fila");return Integer.parseInt(str(t.getValueAt(r,0)));}
    /** Construye la vista del catálogo de plantas y su controlador. */
    JComponent plantas(){
        vista.PlantasJFrame panel=new vista.PlantasJFrame();
        new controlador.ControladorPlantas(
            panel, new servicios.ServicioPlantas(cx), userId);
        return panel;
    }
    /** Construye la vista de afecciones y su controlador. */
    JComponent plagas(){
        vista.PlagasJFrame panel=new vista.PlagasJFrame();
        new controlador.ControladorAfecciones(
            panel, new servicios.ServicioAfecciones(cx));
        return panel;
    }
    /** Construye la vista de lotes propios del agricultor. */
    JComponent lotes(){
        vista.LotesJFrame panel=new vista.LotesJFrame();
        new controlador.ControladorLotes(
            panel, new servicios.ServicioCultivos(cx), userId);
        return panel;
    }
    /** Construye la vista de avances propios del agricultor. */
    JComponent avances(){
        vista.AvancesJFrame panel=new vista.AvancesJFrame();
        new controlador.ControladorAvances(
            panel, new servicios.ServicioCultivos(cx), userId);
        return panel;
    }
    /** Construye la vista de recomendaciones de cuidado y cosecha. */
    JComponent guias(){
        vista.GuiasJFrame panel=new vista.GuiasJFrame();
        new controlador.ControladorGuias(
            panel, new servicios.ServicioPlantas(cx),
            new servicios.ServicioCultivos(cx), userId);
        return panel;
    }
    /** Construye la vista para enviar una solicitud de diagnóstico. */
    JComponent solicitar(){
        vista.SolicitarDiagnosticoJFrame panel=
            new vista.SolicitarDiagnosticoJFrame();
        new controlador.ControladorSolicitudDiagnostico(
            panel, new servicios.ServicioDiagnosticos(cx), userId);
        return panel;
    }
    /** Construye la vista que usan los agrónomos para atender diagnósticos. */
    JComponent diagnosticar(){
        vista.DiagnosticosJFrame panel=new vista.DiagnosticosJFrame();
        new controlador.ControladorDiagnosticos(
            panel, new servicios.ServicioDiagnosticos(cx), userId);
        return panel;
    }
    /** Construye la vista de solicitudes y resultados del agricultor. */
    JComponent misSolicitudes(){
        vista.MisSolicitudesJFrame panel=new vista.MisSolicitudesJFrame();
        new controlador.ControladorMisSolicitudes(
            panel, new servicios.ServicioDiagnosticos(cx), userId);
        return panel;
    }
    /** Construye la bandeja de notificaciones filtrada para el usuario y rol. */
    JComponent notificaciones(){
        vista.NotificacionesJFrame panel=new vista.NotificacionesJFrame();
        new controlador.ControladorNotificaciones(
            panel, new servicios.ServicioNotificaciones(cx), userId, role);
        return panel;
    }
    /** Agrupa las operaciones de autenticación e inicialización de cuentas. */
    static class Auth{
        /** Deriva un hash de contraseña con sal aleatoria antes de guardarlo. */
        static String hash(char[] pass)throws Exception{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);PBEKeySpec spec=new PBEKeySpec(pass,salt,180000,256);byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return "180000:"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(key);}
        /** Compara de forma segura la contraseña ingresada con el hash guardado. */
        static boolean verify(char[] pass,String saved)throws Exception{String[] parts=saved.split(":");PBEKeySpec spec=new PBEKeySpec(pass,Base64.getDecoder().decode(parts[1]),Integer.parseInt(parts[0]),256);byte[] candidate=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return java.security.MessageDigest.isEqual(candidate,Base64.getDecoder().decode(parts[2]));}
        /**
         * Si no hay usuarios, solicita una contraseña para cada rol mediante
         * el panel visual; verifica la longitud y guarda únicamente el hash.
         */
        static void seed() throws Exception {
            if (((Number) scalar(
                    "SELECT COUNT(*) FROM USUARIO")).intValue() > 0) {
                return;
            }
            message("Primera ejecución: configure las contraseñas de los tres "
                + "usuarios. No se muestran ni se guardan en texto plano.");
            for (String role : new String[]{
                    "ADMINISTRADOR", "AGRONOMO", "AGRICULTOR"}) {
                String login = role.toLowerCase();
                ContrasenaInicialJPanel formulario =
                    new ContrasenaInicialJPanel();
                require(JOptionPane.showConfirmDialog(
                        null, formulario, "Contraseña inicial para " + login,
                        JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION,
                    "Inicialización cancelada");
                char[] password = formulario.contrasenaIngresada();
                require(password.length >= 8,
                    "Contraseña de al menos 8 caracteres");
                exec(
                    "INSERT INTO USUARIO(NOMBRE,NOMBRE_USUARIO,CLAVE_HASH,ROL) "
                    + "VALUES(?,?,?,?)",
                    role, login, hash(password), role);
            }
        }
        /**
         * Presenta el panel de credenciales en cada intento y valida contra la
         * base. También mantiene el máximo de intentos, los bloqueos y el rol
         * asignado a la sesión.
         */
        static boolean login() throws Exception {
            for (int attempt = 0; attempt < 5; attempt++) {
                InicioSesionJPanel formulario = new InicioSesionJPanel();
                if (JOptionPane.showConfirmDialog(
                        null, formulario, "Inicio de sesión",
                        JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                    return false;
                }

                String nombreUsuario = formulario.usuarioIngresado().trim();
                List<Object[]> rows = query(
                    "SELECT ID_USUARIO,CLAVE_HASH,ROL,INTENTOS_FALLIDOS,"
                    + "BLOQUEO_HASTA,ACTIVO FROM USUARIO "
                    + "WHERE NOMBRE_USUARIO=?",
                    nombreUsuario);
                if (rows.isEmpty()) {
                    message("Credenciales inválidas");
                    continue;
                }

                Object[] usuario = rows.get(0);
                int id = ((Number) usuario[0]).intValue();
                if (((Number) usuario[5]).intValue() != 1) {
                    message("Usuario inactivo");
                    continue;
                }

                String blocked = str(usuario[4]);
                if (!blocked.isEmpty()
                        && LocalDateTime.parse(blocked).isAfter(
                            LocalDateTime.now())) {
                    message("Bloqueado hasta " + blocked);
                    continue;
                }

                if (verify(
                        formulario.contrasenaIngresada(), str(usuario[1]))) {
                    exec(
                        "UPDATE USUARIO SET INTENTOS_FALLIDOS=0,"
                        + "BLOQUEO_HASTA=NULL WHERE ID_USUARIO=?",
                        id);
                    userId = id;
                    role = str(usuario[2]);
                    userName = nombreUsuario;
                    return true;
                }

                int failed = ((Number) usuario[3]).intValue() + 1;
                if (failed >= 3) {
                    exec(
                        "UPDATE USUARIO SET INTENTOS_FALLIDOS=0,"
                        + "BLOQUEO_HASTA=? WHERE ID_USUARIO=?",
                        LocalDateTime.now().plusMinutes(5).toString(), id);
                    message("Tres intentos fallidos. Bloqueado cinco minutos.");
                } else {
                    exec(
                        "UPDATE USUARIO SET INTENTOS_FALLIDOS=? "
                        + "WHERE ID_USUARIO=?",
                        failed, id);
                    message("Credenciales inválidas");
                }
            }
            return false;
        }
    }
}
