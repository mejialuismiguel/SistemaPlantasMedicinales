package vista;
import javax.swing.*;
/** Pantalla base editable; el flujo operativo actual está en plantas.Main. */
public class PlagasJFrame extends JFrame {
 private JLabel titulo;
 public PlagasJFrame(){initComponents();}
 private void initComponents(){
  titulo=new JLabel("Plagas",SwingConstants.CENTER);
  setTitle("Plagas");setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
  getContentPane().setLayout(new java.awt.BorderLayout());getContentPane().add(titulo,java.awt.BorderLayout.CENTER);
  setSize(640,420);setLocationRelativeTo(null);
 }
}
