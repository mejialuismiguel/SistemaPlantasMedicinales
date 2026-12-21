package modelo.catalogo;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

/** Entidad de dominio para describir y validar una afección de una planta. */
public class PlagaEnfermedad implements Validable {
    int idAfeccion;
    String nombre;
    String tipo;
    String sintomas;
    String tratamientoSugerido;

    /** Informa si falta el nombre mínimo requerido para identificar la afección. */
    @Override
    public List<String> validar() {
        return nombre == null || nombre.length() < 3
            ? List.of("Nombre de afección inválido") : List.of();
    }
}
