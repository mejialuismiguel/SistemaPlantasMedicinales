package modelo.usuario;
import java.util.*;
import java.time.*;
import enums.*;
import modelo.usuario.*;
import modelo.catalogo.*;
import modelo.cultivo.*;
import modelo.diagnostico.*;

// Aplicación de herencia
// Aplicación de clases abstractas
/**
 * Clase abstracta intermedia que agrupa a agrónomos y administradores bajo un
 * mismo tipo. Actualmente no agrega campos ni métodos; cada rol concreto define
 * su comportamiento y sus permisos.
 */
public abstract class PersonalTecnico extends Usuario {
}
