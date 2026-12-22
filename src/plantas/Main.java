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
import enums.Permiso;
import interfaces.Autorizable;
import modelo.usuario.Administrador;
import modelo.usuario.Agricultor;
import modelo.usuario.Agronomo;
import modelo.usuario.Usuario;
import vista.ConfirmacionJDialog;
import vista.ContrasenaInicialJDialog;
import vista.ErrorJDialog;
import vista.InicioSesionJDialog;
import vista.MensajeJDialog;

/**
 * Punto de entrada y ventana principal de la aplicación.
 * Prepara los datos locales, autentica al usuario y monta los formularios
 * permitidos para su rol.
 */
public class Main extends JFrame {
    static final Path ROOT=Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    static final Path DB=ROOT.resolve("datos/plantas_medicinales.db");
    static Connection cx;
    static int userId; static String role, userName;
    static Usuario usuarioActual;
    private final Map<Integer, Screen> pantallasPorIndice = new HashMap<>();
    /** Inicializa almacenamiento y muestra la ventana dentro del hilo de Swing. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Files.createDirectories(DB.getParent());
                Files.createDirectories(ROOT.resolve("imagenes/cultivos"));
                Files.createDirectories(ROOT.resolve("imagenes/diagnosticos"));
                cx = conexion.ConexionSQLite.abrir();
                Schema.init();
                Auth.seed();
                if (Auth.login()) {
                    new Main().setVisible(true);
                } else {
                    System.exit(0);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                ErrorJDialog dialogo = new ErrorJDialog(null);
                dialogo.setTitle("Error");
                dialogo.setMensaje("No se pudo iniciar: " + ex.getMessage()
                    + "\nInstale sqlite-jdbc y revise README.md");
                dialogo.setVisible(true);
            }
        });
    }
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
        cambiarUsuario.addActionListener(
            new java.awt.event.ActionListener() {
                public void actionPerformed(
                        java.awt.event.ActionEvent evento) {
                    cambiarUsuarioActionPerformed(evento);
                }
            });
        panelAcciones.add(cambiarUsuario);
        getContentPane().add(panelAcciones, java.awt.BorderLayout.SOUTH);

        tabs.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evento) {
                tabsStateChanged(evento);
            }
        });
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
        configurarPestanasPorPermisos();
    }
    /** Muestra y conecta las pantallas autorizadas para el usuario autenticado. */
    private void configurarPestanasPorPermisos() {
        Autorizable autorizacion = usuarioActual;
        require(autorizacion != null, "No hay un usuario autenticado");
        Set<String> permitidas = new HashSet<>();
        if (autorizacion.tienePermiso(Permiso.GESTIONAR_CATALOGO)) {
            permitidas.addAll(Arrays.asList("Plantas", "Plagas"));
        }
        if (autorizacion.tienePermiso(Permiso.GESTIONAR_CULTIVOS)) {
            permitidas.addAll(Arrays.asList(
                "Lotes", "Avances", "Cuidados y cosecha"
            ));
        }
        if (autorizacion.tienePermiso(Permiso.SOLICITAR_DIAGNOSTICOS)) {
            permitidas.add("Solicitar diagnóstico");
        }
        if (autorizacion.tienePermiso(Permiso.CONSULTAR_DIAGNOSTICOS)) {
            permitidas.add("Mis solicitudes");
        }
        if (autorizacion.tienePermiso(Permiso.GESTIONAR_DIAGNOSTICOS)) {
            permitidas.add("Diagnosticar");
        }
        if (autorizacion.tienePermiso(Permiso.RECIBIR_NOTIFICACIONES)) {
            permitidas.add("Notificaciones");
        }
        for (int i = tabs.getTabCount() - 1; i >= 0; i--) {
            if (!permitidas.contains(tabs.getTitleAt(i))) {
                tabs.removeTabAt(i);
            }
        }
        if (permitidas.contains("Plantas")) tab("Plantas", this::plantas);
        if (permitidas.contains("Plagas")) tab("Plagas", this::plagas);
        if (permitidas.contains("Lotes")) tab("Lotes", this::lotes);
        if (permitidas.contains("Avances")) tab("Avances", this::avances);
        if (permitidas.contains("Cuidados y cosecha")) {
            tab("Cuidados y cosecha", this::guias);
        }
        if (permitidas.contains("Solicitar diagnóstico")) {
            tab("Solicitar diagnóstico", this::solicitar);
        }
        if (permitidas.contains("Mis solicitudes")) {
            tab("Mis solicitudes", this::misSolicitudes);
        }
        if (permitidas.contains("Diagnosticar")) {
            tab("Diagnosticar", this::diagnosticar);
        }
        if (permitidas.contains("Notificaciones")) {
            tab("Notificaciones", this::notificaciones);
        }
    }
    /** Cierra la sesión actual antes de pedir credenciales para otra cuenta. */
    private void cambiarUsuarioActionPerformed(
            java.awt.event.ActionEvent evento) {//GEN-FIRST:event_cambiarUsuarioActionPerformed
        ConfirmacionJDialog confirmacion = new ConfirmacionJDialog(this);
        confirmacion.setTitle("Cambiar de usuario");
        confirmacion.setPregunta(
            "¿Cerrar la sesión actual y volver al inicio de sesión?");
        confirmacion.setVisible(true);
        if (!confirmacion.fueConfirmado()) {
            return;
        }
        dispose();
        userId = 0;
        usuarioActual = null;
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
            ErrorJDialog dialogo = new ErrorJDialog(this);
            dialogo.setTitle("Error");
            dialogo.setMensaje(
                "No se pudo cambiar de usuario: " + ex.getMessage());
            dialogo.setVisible(true);
            System.exit(1);
        }
    }//GEN-LAST:event_cambiarUsuarioActionPerformed
    /** Fábrica de contenido para una pestaña ya declarada en el formulario visual. */
    interface Screen {JComponent make() throws Exception;}
    /** Asocia una pantalla con la pestaña correspondiente de Main.form. */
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
        pantallasPorIndice.put(index, screen);
        reload(holder,screen);
    }
    /** Recarga la pantalla de la pestaña que el usuario acaba de seleccionar. */
    private void tabsStateChanged(javax.swing.event.ChangeEvent evento) {//GEN-FIRST:event_tabsStateChanged
        int indice = tabs.getSelectedIndex();
        Screen pantalla = pantallasPorIndice.get(indice);
        if (pantalla != null) {
            reload((JPanel) tabs.getComponentAt(indice), pantalla);
        }
    }//GEN-LAST:event_tabsStateChanged
    /** Crea el subtipo de usuario que corresponde al rol persistido. */
    private static Usuario crearUsuario(String rol) {
        switch (rol) {
            case "ADMINISTRADOR":
                return new Administrador();
            case "AGRONOMO":
                return new Agronomo();
            case "AGRICULTOR":
                return new Agricultor();
            default:
                throw new IllegalArgumentException("Rol desconocido: " + rol);
        }
    }
    /** Vuelve a crear una pantalla para reflejar los datos actuales. */
    void reload(JPanel holder, Screen screen) {
        holder.removeAll();
        try {
            holder.add(screen.make());
        } catch (Exception ex) {
            ErrorJDialog dialogo = new ErrorJDialog(this);
            dialogo.setTitle("Error");
            dialogo.setMensaje(
                "No se pudo cargar la pantalla: " + ex.getMessage());
            dialogo.setVisible(true);
            ex.printStackTrace();
        }
        holder.revalidate();
        holder.repaint();
    }
    /** Ejecuta una instrucción SQL que no devuelve filas. */
    static void sql(String q)throws SQLException{try(Statement s=cx.createStatement()){s.execute(q);}}
    /** Ejecuta una escritura con parámetros y devuelve las filas afectadas. */
    static int exec(String q,Object...v)throws SQLException{try(PreparedStatement p=cx.prepareStatement(q)){for(int i=0;i<v.length;i++)p.setObject(i+1,v[i]);return p.executeUpdate();}}
    /** Ejecuta una consulta parametrizada y devuelve cada fila como valores. */
    static List<Object[]> query(String q,Object...v)throws SQLException{List<Object[]> out=new ArrayList<>();try(PreparedStatement p=cx.prepareStatement(q)){for(int i=0;i<v.length;i++)p.setObject(i+1,v[i]);try(ResultSet rs=p.executeQuery()){int n=rs.getMetaData().getColumnCount();while(rs.next()){Object[] row=new Object[n];for(int i=0;i<n;i++)row[i]=rs.getObject(i+1);out.add(row);}}}return out;}
    /** Devuelve la primera columna de la primera fila, por ejemplo un conteo. */
    static Object scalar(String q,Object...v)throws SQLException{List<Object[]> x=query(q,v);return x.isEmpty()?null:x.get(0)[0];}
    /** Convierte valores SQL nulos a texto vacío para su presentación. */
    static String str(Object o){return o==null?"":o.toString();}
    /** Detiene una operación cuando una condición de negocio no se cumple. */
    static void require(boolean b,String msg){if(!b)throw new IllegalArgumentException(msg);}
    /** Muestra un aviso sencillo al usuario. */
    static void message(String texto) {
        MensajeJDialog dialogo = new MensajeJDialog(null);
        dialogo.setTitle("Mensaje");
        dialogo.setMensaje(texto);
        dialogo.setVisible(true);
    }
    /** Construye la vista del catálogo de plantas. */
    JComponent plantas(){
        return new vista.PlantasJFrame(cx, userId);
    }
    /** Construye la vista del catálogo de afecciones. */
    JComponent plagas(){
        return new vista.PlagasJFrame(cx);
    }
    /** Construye la vista de lotes propios del agricultor. */
    JComponent lotes(){
        return new vista.LotesJFrame(cx, userId);
    }
    /** Construye la vista de avances propios del agricultor. */
    JComponent avances(){
        return new vista.AvancesJFrame(cx, userId);
    }
    /** Construye la vista de recomendaciones de cuidado y cosecha. */
    JComponent guias(){
        return new vista.GuiasJFrame(cx, userId);
    }
    /** Construye la vista para enviar una solicitud de diagnóstico. */
    JComponent solicitar(){
        return new vista.SolicitarDiagnosticoJFrame(cx, userId);
    }
    /** Construye la vista que usan los agrónomos para atender diagnósticos. */
    JComponent diagnosticar(){
        return new vista.DiagnosticosJFrame(cx, userId);
    }
    /** Construye la vista de solicitudes y resultados del agricultor. */
    JComponent misSolicitudes(){
        return new vista.MisSolicitudesJFrame(cx, userId);
    }
    /** Construye la bandeja de notificaciones filtrada para el usuario y rol. */
    JComponent notificaciones(){
        return new vista.NotificacionesJFrame(cx, userId, role);
    }
    /** Agrupa las operaciones de autenticación e inicialización de cuentas. */
    static class Auth{
        /**
         * Deriva un hash con una sal aleatoria. El texto guardado contiene las
         * iteraciones, la sal y el resultado; nunca almacena la contraseña.
         */
        static String hash(char[] pass)throws Exception{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);PBEKeySpec spec=new PBEKeySpec(pass,salt,180000,256);byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return "180000:"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(key);}
        /** Compara de forma segura la contraseña ingresada con el hash guardado. */
        static boolean verify(char[] pass,String saved)throws Exception{String[] parts=saved.split(":");PBEKeySpec spec=new PBEKeySpec(pass,Base64.getDecoder().decode(parts[1]),Integer.parseInt(parts[0]),256);byte[] candidate=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Arrays.fill(pass,'\0');return java.security.MessageDigest.isEqual(candidate,Base64.getDecoder().decode(parts[2]));}
        /**
         * Si no hay usuarios, solicita una contraseña para cada rol mediante
         * el diálogo visual; verifica la longitud y guarda únicamente el hash.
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
                ContrasenaInicialJDialog formulario =
                    new ContrasenaInicialJDialog(null);
                formulario.setTitle("Contraseña inicial para " + login);
                formulario.setVisible(true);
                require(formulario.fueAceptado(), "Inicialización cancelada");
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
         * Presenta el diálogo de credenciales en cada intento y valida contra la
         * base. También mantiene el máximo de intentos, los bloqueos y el rol
         * asignado a la sesión.
         */
        static boolean login() throws Exception {
            for (int attempt = 0; attempt < 5; attempt++) {
                InicioSesionJDialog formulario = new InicioSesionJDialog(null);
                formulario.setTitle("Inicio de sesión");
                formulario.setVisible(true);
                if (!formulario.fueAceptado()) {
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
                    Usuario usuarioAutenticado =
                        crearUsuario(str(usuario[2]));
                    exec(
                        "UPDATE USUARIO SET INTENTOS_FALLIDOS=0,"
                        + "BLOQUEO_HASTA=NULL WHERE ID_USUARIO=?",
                        id);
                    userId = id;
                    usuarioActual = usuarioAutenticado;
                    role = usuarioAutenticado.getRol();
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
