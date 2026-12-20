package vista;
import javax.swing.*;
/** Pantalla base editable; el flujo operativo actual está en plantas.Main. */
public class PrincipalJFrame extends JFrame {
 private JLabel titulo;
 public PrincipalJFrame(){initComponents();}
 private void initComponents(){
  titulo=new JLabel("Principal",SwingConstants.CENTER);
  setTitle("Principal");setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
  getContentPane().setLayout(new java.awt.BorderLayout());getContentPane().add(titulo,java.awt.BorderLayout.CENTER);
  setSize(640,420);setLocationRelativeTo(null);
 }
}
