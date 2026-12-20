package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public class Agricultor extends Usuario {public String getRol(){return "AGRICULTOR";}public boolean tienePermiso(Permiso p){return p==Permiso.GESTIONAR_CULTIVOS||p==Permiso.SOLICITAR_DIAGNOSTICOS||p==Permiso.CONSULTAR_DIAGNOSTICOS;}}
