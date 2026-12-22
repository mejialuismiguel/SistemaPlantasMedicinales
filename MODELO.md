# Modelo del sistema

## Estructura de la aplicación

Los formularios contienen los eventos, las validaciones y las operaciones SQL
de sus flujos. `Main` inicializa la conexión, autentica y usa el permiso del
modelo de usuario para montar las pestañas:

```mermaid
flowchart LR
    M["Main: arranque y autenticación"] --> A["Usuario concreto / Autorizable"]
    A --> P["Pestañas permitidas"]
    M --> V["Formulario Swing"]
    V --> E["Evento del botón"]
    E --> SQL["JDBC y validaciones"]
    SQL --> DB[("SQLite")]
```

La pantalla Swing muestra los controles y recoge entradas. Al pulsar un botón,
su evento ejecuta las validaciones, consultas y transacciones necesarias desde
el propio formulario. `Main` se encarga del inicio de sesión y la conexión;
para la navegación consulta `Autorizable.tienePermiso()` sobre el subtipo
concreto del usuario autenticado.

Los records `*Ficha` y `*Opcion` se usan para transportar datos de consulta a
las vistas. Los records `Registro*` representan entradas de operaciones. Las
clases de entidad dentro de `modelo/` describen conceptos del dominio; los
formularios usan DTOs para cargar y guardar los datos de cada flujo.

## Relaciones persistidas

El siguiente diagrama resume las claves foráneas de `Schema.java`. La tabla
`PLANTA_AFECCION` resuelve la relación muchos-a-muchos entre plantas y
afecciones; `PLANTA_PARTE` guarda las partes seleccionadas.

```mermaid
erDiagram
    USUARIO ||--o{ LOTE_SIEMBRA : "agricultor propietario"
    PLANTA_MEDICINAL ||--o{ LOTE_SIEMBRA : "se cultiva en"
    PLANTA_MEDICINAL ||--o{ PLANTA_PARTE : "tiene"
    PLANTA_MEDICINAL ||--o{ PLANTA_AFECCION : "se asocia"
    PLAGA_ENFERMEDAD ||--o{ PLANTA_AFECCION : "se asocia"
    LOTE_SIEMBRA ||--o{ AVANCE_CRECIMIENTO : "registra"
    ETAPA_FENOLOGICA ||--o{ AVANCE_CRECIMIENTO : "clasifica"
    ETAPA_FENOLOGICA o|--o{ LOTE_SIEMBRA : "etapa actual opcional"
    LOTE_SIEMBRA ||--o{ SOLICITUD_DIAGNOSTICO : "origina"
    SOLICITUD_DIAGNOSTICO ||--o| DIAGNOSTICO : "puede producir"
    USUARIO ||--o{ DIAGNOSTICO : "agronomo responsable"
    SOLICITUD_DIAGNOSTICO ||--o{ SOLICITUD_EVIDENCIA : "puede requerir"
    USUARIO ||--o{ SOLICITUD_EVIDENCIA : "agronomo solicitante"
    USUARIO ||--o{ NOTIFICACION : "destinatario"
    SOLICITUD_DIAGNOSTICO o|--o{ NOTIFICACION : "referencia opcional"
    AVANCE_CRECIMIENTO ||--o| FOTOGRAFIA : "foto opcional"
    SOLICITUD_DIAGNOSTICO ||--o{ FOTOGRAFIA : "fotos iniciales"
    SOLICITUD_EVIDENCIA ||--o{ FOTOGRAFIA : "fotos de respuesta"
```

`FOTOGRAFIA` tiene tres claves foráneas posibles y una restricción que exige que
exactamente una de ellas tenga valor. Un índice único limita a una fotografía
por avance. Los límites de 1–5 fotografías para una solicitud y una respuesta
se validan en los servicios, no mediante cardinalidades de la base de datos.

Las claves foráneas están habilitadas al abrir SQLite. Los detalles de campos,
roles y reglas de negocio están en [REQUISITOS.md](./REQUISITOS.md).

## Jerarquía de usuarios declarada

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        +getRol(): String
        +tienePermiso(permiso: Permiso): boolean
        +estaBloqueado(): boolean
    }
    class PersonalTecnico {
        <<abstract>>
        +puedeGestionarCatalogo(): boolean
    }
    class Administrador
    class Agronomo
    class Agricultor
    Usuario <|-- PersonalTecnico
    PersonalTecnico <|-- Administrador
    PersonalTecnico <|-- Agronomo
    Usuario <|-- Agricultor
```

Esta jerarquía existe en `modelo/usuario/`. Después de validar las credenciales,
`Main` crea el subtipo concreto y consulta sus permisos mediante `Autorizable`
para decidir qué pestañas mostrar.

## Conceptos de POO relacionados con la rúbrica

| Concepto | Evidencia en el código | Alcance real |
|---|---|---|
| Aplicación de asociaciones | `Schema.java` define claves foráneas y la tabla puente `PLANTA_AFECCION`; `PlantaAfeccion`, `LoteSiembra` y `SolicitudDiagnostico` representan relaciones mediante IDs. | Las relaciones persistidas están protegidas en SQLite. Varias entidades Java guardan IDs en vez de referencias directas a otros objetos. |
| Aplicación de herencia | `Agricultor` hereda de `Usuario`; `Administrador` y `Agronomo` heredan de `PersonalTecnico`, que a su vez hereda de `Usuario`. | Las subclases representan datos y permisos específicos de cada rol. |
| Aplicación de clases abstractas | `Usuario` define el contrato de rol y permisos; `PersonalTecnico` agrupa los dos roles técnicos. | `Main` instancia el subtipo concreto después de autenticar; las clases abstractas no se instancian directamente. |
| Aplicación interfaces | `Autorizable` define `tienePermiso()` y `Usuario` implementa el contrato; `FormularioModal` también se usa en los diálogos. | `Main` consulta `Autorizable` para decidir qué pestañas habilitar; los paneles modales usan su interfaz para conectar Aceptar y Cancelar. |
| Aplicación de polimorfismo | `Agricultor`, `Agronomo` y `Administrador` implementan permisos distintos mediante `tienePermiso()`. | Tras autenticar, `Main` guarda el subtipo concreto como `Usuario` y consulta permisos mediante `Autorizable`; el resultado cambia las pestañas disponibles. |

Los comentarios de las clases relacionadas explican estas decisiones junto al
código. Para la exposición, conviene diferenciar entre una estructura ya
declarada y su uso efectivo en los flujos activos; los comentarios documentan
la implementación, pero por sí solos no sustituyen esa integración.
