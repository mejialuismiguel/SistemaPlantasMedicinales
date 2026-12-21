package controlador;
import javax.swing.*;

/**
 * Clase abstracta con utilidades comunes para mostrar mensajes.
 * Actualmente ningún controlador activo la extiende: cada vista gestiona sus
 * propios avisos, por lo que no se presenta como una abstracción integrada.
 */
public abstract class ControladorBase {
 /** Informa al usuario de un resultado sin indicar un error. */
 protected void informar(String mensaje){JOptionPane.showMessageDialog(null,mensaje);}
 /** Muestra el motivo de una operación fallida. */
 protected void error(Exception e){JOptionPane.showMessageDialog(null,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
