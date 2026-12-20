package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class Administrador extends PersonalTecnico {public String getRol(){return "ADMINISTRADOR";}public boolean tienePermiso(Permiso p){return p==Permiso.GESTIONAR_CATALOGO;}}
