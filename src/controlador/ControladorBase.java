package controlador;
import vista.DialogoPersonalizado;

/**
 * Clase abstracta con utilidades comunes para mostrar mensajes.
 * Actualmente ningún controlador activo la extiende: cada vista gestiona sus
 * propios avisos, por lo que no se presenta como una abstracción integrada.
 */
public abstract class ControladorBase {
 /** Informa al usuario de un resultado sin indicar un error. */
 protected void informar(String mensaje){DialogoPersonalizado.mostrarMensaje(null,"Mensaje",mensaje);}
 /** Muestra el motivo de una operación fallida. */
 protected void error(Exception e){DialogoPersonalizado.mostrarError(null,"Error",e.getMessage());}
}
