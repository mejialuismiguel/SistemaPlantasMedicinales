package controlador;
import javax.swing.*;

/**
 * Base con utilidades para mostrar mensajes desde controladores.
 * Los controladores activos actualmente muestran sus mensajes desde cada vista.
 */
public abstract class ControladorBase {
 /** Informa al usuario de un resultado sin indicar un error. */
 protected void informar(String mensaje){JOptionPane.showMessageDialog(null,mensaje);}
 /** Muestra el motivo de una operación fallida. */
 protected void error(Exception e){JOptionPane.showMessageDialog(null,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
