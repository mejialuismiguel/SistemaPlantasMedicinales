package vista;
import javax.swing.*;
/** Pantalla base editable; el flujo operativo actual está en plantas.Main. */
public class LotesJFrame extends JFrame {
 private JLabel titulo;
 public LotesJFrame(){initComponents();}
 private void initComponents(){
  titulo=new JLabel("Lotes",SwingConstants.CENTER);
  setTitle("Lotes");setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
  getContentPane().setLayout(new java.awt.BorderLayout());getContentPane().add(titulo,java.awt.BorderLayout.CENTER);
  setSize(640,420);setLocationRelativeTo(null);
 }
}
