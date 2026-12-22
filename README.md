# Sistema de gestión de plantas medicinales y cultivos

Aplicación de escritorio Java Swing para administrar plantas medicinales,
afecciones, cultivos y solicitudes de diagnóstico. Esta entrega es un prototipo
funcional en evolución; consulta [REQUISITOS.md](./REQUISITOS.md) para los
requisitos descritos y [MODELO.md](./MODELO.md) para el flujo y las relaciones
principales. Para preparar la exposición de los conceptos POO de la rúbrica,
consulta también [DEFENSA_RUBRICA_POO.md](./DEFENSA_RUBRICA_POO.md).

## Requisitos para ejecutar

- JDK 17 o posterior.
- Apache Ant disponible en la terminal (`ant -version`).
- Controlador JDBC de SQLite Xerial en `lib/`. El proyecto local usa
  `sqlite-jdbc-3.55.0.0.jar`, pero los archivos JAR de `lib/` no se incluyen en
  Git. Si falta, descarga `org.xerial:sqlite-jdbc:3.55.0.0` desde Maven Central
  y coloca el JAR en esa carpeta.

El objetivo de Ant compila con `--release 17` y añade los JAR de `lib/` al
classpath.

## Compilar y ejecutar

1. Abre la carpeta del proyecto en VS Code.
2. Abre una terminal integrada en la raíz del proyecto.
3. Compila con `ant compile`.
4. Ejecuta con `ant run`. Este objetivo compila antes de iniciar la aplicación.

También puedes ejecutar `ant run` desde PowerShell o desde una terminal de
NetBeans, siempre desde la raíz del proyecto. No se requiere una configuración
`launch.json` de VS Code.

## Primer inicio y datos locales

La aplicación crea `datos/plantas_medicinales.db` y las carpetas
`imagenes/cultivos` e `imagenes/diagnosticos` si no existen. En una base nueva
solicita establecer contraseñas de al menos 8 caracteres para estas cuentas:

| Usuario | Rol |
|---|---|
| `administrador` | Administrador |
| `agronomo` | Agrónomo |
| `agricultor` | Agricultor |

Las contraseñas se almacenan como hashes PBKDF2-HMAC-SHA256 con sal aleatoria.
No hay contraseñas predeterminadas. Después, inicia sesión con el nombre de
usuario y la contraseña que configuraste.

La base de datos y las imágenes son datos locales y están excluidos de Git.
Conserva una copia de `datos/` e `imagenes/` si necesitas respaldar la
información; no los reemplaces si ya contienen datos que quieras conservar.

## Funciones por rol

| Rol | Funciones disponibles |
|---|---|
| Administrador | Catálogo de plantas y catálogo de plagas y enfermedades. |
| Agrónomo | Catálogos, atención de solicitudes de diagnóstico y notificaciones. |
| Agricultor | Lotes, avances, cuidados y cosecha, solicitudes de diagnóstico, mis solicitudes y notificaciones. |

Los flujos principales cubren el registro y edición de plantas, la gestión y
consulta de afecciones, los lotes y avances, las recomendaciones de cultivo,
las solicitudes de diagnóstico, la emisión de diagnósticos, las solicitudes
de evidencia y las notificaciones. Las fotografías de diagnóstico admiten
JPG/JPEG/PNG, con un máximo de 5 MB por archivo y de 1 a 5 imágenes donde el
flujo las requiere.

## Estructura del código

- `src/vista`: formularios Swing; sus eventos validan datos y ejecutan las
  consultas y escrituras SQL de cada flujo.
- `src/interfaces`: `Autorizable`, que define la consulta de permisos usada por
  `Main` para decidir qué pestañas puede abrir cada rol.
- `src/modelo`: entidades y tipos de transferencia de datos.
- `src/conexion`: conexión JDBC.
- `src/plantas/Main.java`: inicio, autenticación, navegación por rol y montaje
  de los formularios.
- `src/plantas/Schema.java`: creación del esquema SQLite.

La aplicación refresca los datos de las vistas al entrar en sus pestañas. En
esta versión de aprendizaje, cada formulario contiene las acciones de sus
botones y el acceso JDBC directo. Consulta los documentos de requisitos y
modelo antes de ampliar estos flujos.

### Seguir una acción desde el diseñador

En NetBeans, haz doble clic en un botón del formulario para abrir su método
`...ActionPerformed`. El archivo `.form` conserva la asociación del control
con el evento; en Java, `initComponents()` conecta ese evento con el método.
Las marcas `//GEN-FIRST:event_...` y `//GEN-LAST:event_...` permiten al
diseñador reconocer y abrir el bloque de código. Son comentarios para NetBeans:
no cambian la ejecución y no conviene quitarlos ni renombrarlos.

Al leer el handler, sigue la operación hacia los métodos auxiliares del mismo
formulario: suelen consultar opciones, validar, guardar y actualizar la vista.
Cada captura, confirmación, mensaje o error tiene su propio `JDialog` y archivo
`.form`. En los diálogos de captura, Aceptar y Cancelar cierran la ventana; el
formulario principal consulta si fue aceptada para continuar o cancelar.

## Limitaciones conocidas

- `Main` presenta los diálogos de inicio de sesión y contraseña inicial; los
  campos y los eventos de sus botones están definidos en sus propios
  formularios.
- En las solicitudes se registra la ubicación y cantidad de fotografías, pero
  no se muestran miniaturas dentro de la aplicación.
- El repositorio no incluye una suite integral de pruebas de aceptación
  automatizadas; la compilación no sustituye la verificación manual de cada
  flujo y rol.
- La especificación de [REQUISITOS.md](./REQUISITOS.md) refleja el
  comportamiento observado y debe contrastarse con la consigna original del
  curso.
