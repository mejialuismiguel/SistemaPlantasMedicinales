package modelo.usuario;
import java.util.*;
import java.time.*;
import interfaces.Validable;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

public abstract class Usuario {int idUsuario;String nombre,nombreUsuario,claveHash;boolean activo=true;int intentosFallidos;LocalDateTime bloqueoHasta;public abstract String getRol();public abstract boolean tienePermiso(Permiso permiso);public boolean estaBloqueado(){return bloqueoHasta!=null&&bloqueoHasta.isAfter(LocalDateTime.now());}}
