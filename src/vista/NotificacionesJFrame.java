package vista;
import javax.swing.*;
/** Pantalla base editable; el flujo operativo actual está en plantas.Main. */
public class NotificacionesJFrame extends JFrame {
 private JLabel titulo;
 public NotificacionesJFrame(){initComponents();}
 private void initComponents(){
  titulo=new JLabel("Notificaciones",SwingConstants.CENTER);
  setTitle("Notificaciones");setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
  getContentPane().setLayout(new java.awt.BorderLayout());getContentPane().add(titulo,java.awt.BorderLayout.CENTER);
  setSize(640,420);setLocationRelativeTo(null);
 }
}
