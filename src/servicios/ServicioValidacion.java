package servicios;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class ServicioValidacion {public List<String> validarEntidad(Validable entidad){return entidad.validar();}}
