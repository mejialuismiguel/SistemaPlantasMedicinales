package plantas;
import java.util.*;
import java.time.*;
/** Entidades de dominio y demostracion de POO. */
interface Validable {List<String> validar();}
enum Permiso {GESTIONAR_CATALOGO,GESTIONAR_DIAGNOSTICOS,GESTIONAR_CULTIVOS,SOLICITAR_DIAGNOSTICOS,CONSULTAR_DIAGNOSTICOS}
abstract class Usuario {int idUsuario;String nombre,nombreUsuario,claveHash;boolean activo=true;int intentosFallidos;LocalDateTime bloqueoHasta;abstract String getRol();abstract boolean tienePermiso(Permiso permiso);boolean estaBloqueado(){return bloqueoHasta!=null&&bloqueoHasta.isAfter(LocalDateTime.now());}}
abstract class PersonalTecnico extends Usuario {boolean puedeGestionarCatalogo(){return true;}}
class Administrador extends PersonalTecnico {String getRol(){return "ADMINISTRADOR";}boolean tienePermiso(Permiso p){return p==Permiso.GESTIONAR_CATALOGO;}}
class Agronomo extends PersonalTecnico {String getRol(){return "AGRONOMO";}boolean tienePermiso(Permiso p){return p==Permiso.GESTIONAR_CATALOGO||p==Permiso.GESTIONAR_DIAGNOSTICOS;}}
class Agricultor extends Usuario {String getRol(){return "AGRICULTOR";}boolean tienePermiso(Permiso p){return p==Permiso.GESTIONAR_CULTIVOS||p==Permiso.SOLICITAR_DIAGNOSTICOS||p==Permiso.CONSULTAR_DIAGNOSTICOS;}}
class PlantaMedicinal implements Validable {int idPlanta;String nombreComun,nombreCientifico,propiedadesMedicinales,riego,luzSolar,tipoSuelo,epocaCosecha,horarioCosecha,tecnicaCorte;Set<String> partesAprovechables=new HashSet<>();public List<String> validar(){List<String> e=new ArrayList<>();if(nombreComun==null||nombreComun.length()<3||nombreComun.length()>50)e.add("Nombre común inválido");if(nombreCientifico==null||!nombreCientifico.matches("(?U)\\p{L}+\\s+\\p{L}+"))e.add("Nombre científico inválido");if(partesAprovechables.isEmpty())e.add("Debe seleccionar partes");return e;}}
class PlagaEnfermedad implements Validable {int idAfeccion;String nombre,tipo,sintomas,tratamientoSugerido;public List<String> validar(){return nombre==null||nombre.length()<3?List.of("Nombre de afección inválido"):List.of();}}
class PlantaAfeccion {int idPlanta,idAfeccion;}
class LoteSiembra implements Validable {int idLote,idAgricultor,idPlanta;String nombre;LocalDate fechaSiembra;Integer idEtapaActual;public List<String> validar(){return fechaSiembra==null||fechaSiembra.isAfter(LocalDate.now())?List.of("Fecha de siembra inválida"):List.of();}}
class AvanceCrecimiento implements Validable {int idAvance,idLote,idEtapa;LocalDate fechaObservacion;double alturaPromedio;public List<String> validar(){return alturaPromedio<0.1||alturaPromedio>500?List.of("Altura fuera de rango"):List.of();}}
class EtapaFenologica {int idEtapa,orden;String codigo,nombre;boolean activo=true;}
enum EstadoSolicitud {PENDIENTE,REQUIERE_INFORMACION,DIAGNOSTICADA}
class SolicitudDiagnostico implements Validable {int idSolicitud,idLote;String descripcionSintomas;EstadoSolicitud estado=EstadoSolicitud.PENDIENTE;public List<String> validar(){return descripcionSintomas==null||descripcionSintomas.length()<10?List.of("Síntomas insuficientes"):List.of();}boolean puedeCambiarA(EstadoSolicitud s){return estado==EstadoSolicitud.PENDIENTE&&(s==EstadoSolicitud.REQUIERE_INFORMACION||s==EstadoSolicitud.DIAGNOSTICADA)||estado==EstadoSolicitud.REQUIERE_INFORMACION&&s==EstadoSolicitud.PENDIENTE;}}
class Diagnostico implements Validable {int idDiagnostico,idSolicitud,idAgronomo,idAfeccion;String descripcionDiagnostico,tratamiento;public List<String> validar(){return descripcionDiagnostico==null||tratamiento==null||descripcionDiagnostico.length()<10||tratamiento.length()<10?List.of("Diagnóstico o tratamiento incompleto"):List.of();}}
class SolicitudEvidencia implements Validable {int idSolicitudEvidencia,idSolicitud,idAgronomo;String nota,comentarioRespuesta;LocalDateTime fechaSolicitud,fechaRespuesta;public List<String> validar(){return nota==null||nota.length()<10?List.of("Nota insuficiente"):List.of();}boolean tieneRespuesta(){return fechaRespuesta!=null;}}
class Fotografia {int idFotografia;String nombreArchivo,rutaRelativa,formato;long tamanoBytes;Integer idAvance,idSolicitud,idSolicitudEvidencia;}
class Notificacion {int idNotificacion,idUsuarioDestino;String tipo,mensaje;boolean leida;}
class ServicioValidacion {List<String> validarEntidad(Validable entidad){return entidad.validar();}}
