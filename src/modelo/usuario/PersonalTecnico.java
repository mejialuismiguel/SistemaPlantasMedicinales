package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public abstract class PersonalTecnico extends Usuario {public boolean puedeGestionarCatalogo(){return true;}}
