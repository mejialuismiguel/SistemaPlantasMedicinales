package controlador;
import javax.swing.*;
public abstract class ControladorBase {
 protected void informar(String mensaje){JOptionPane.showMessageDialog(null,mensaje);}
 protected void error(Exception e){JOptionPane.showMessageDialog(null,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
