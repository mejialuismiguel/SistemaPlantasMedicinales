package modelo.catalogo;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Entidad de dominio para describir una afección de una planta. */
public class PlagaEnfermedad {
    int idAfeccion;
    String nombre;
    String tipo;
    String sintomas;
    String tratamientoSugerido;

}
