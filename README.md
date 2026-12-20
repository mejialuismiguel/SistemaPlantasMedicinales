# Sistema de Gestión de Plantas Medicinales y Cultivos

## Entrega de integración: prototipo funcional, NO versión final validada

Proyecto Java Swing/Ant para NetBeans 31 y OpenJDK 26.0.2. Incluye una interfaz operativa básica para CU-01 a CU-12, estructura SQLite y entidades POO en archivos independientes. Se incluyen ocho pares `.java`/`.form` como esqueletos visuales editables, pero NO son los formularios operativos: la UI activa y la mayoría de consultas SQL permanecen en `plantas/Main.java`. Los DAO y servicios se encuentran iniciados, no completamente integrados. Se requiere refactorización y pruebas de aceptación antes de presentar como proyecto definitivo.

## Dependencia obligatoria NO incluida

Descargue **Xerial sqlite-jdbc** desde el repositorio oficial de Maven Central o GitHub xerial/sqlite-jdbc, coloque el JAR en `lib/`. La dependencia no está empaquetada porque no está disponible en este entorno. Si la versión elegida requiere SLF4J, incorpore sus JAR también. El proyecto NO se ejecutará sin el controlador.

## Ejecución

1. Abra la carpeta `SistemaPlantasMedicinales` como proyecto en NetBeans 31 (proyecto Ant freeform) o ejecute `ant run` desde esa carpeta con JDK 26.
2. Copie `sqlite-jdbc-*.jar` a `lib/`.
3. El programa creará `datos/plantas_medicinales.db` y sus 13 tablas en la primera ejecución. Si ya tiene su propia BD, cierre el programa y copie la BD creada con DB Browser for SQLite a `datos/plantas_medicinales.db` antes de ejecutar.
4. En el primer arranque establezca contraseñas de al menos 8 caracteres para `administrador`, `agronomo`, `agricultor`. Se guardan hashes PBKDF2-SHA256 con sal aleatoria.
5. Inicie sesión, registre plantas, afecciones y luego lotes y solicitudes.
6. Se crean automáticamente las carpetas `imagenes/cultivos` e `imagenes/diagnosticos`.

## Funciones cubiertas en el prototipo

CU-01/02: registrar y editar fichas, validar nombres y partes; CU-03/04: afecciones y catálogo; CU-05/06: lotes y avances; CU-07/08: cuidados y cosecha; CU-09: solicitud con fotografías; CU-10/11: emitir diagnóstico o pedir evidencia; CU-12: consultar resultado y responder. Notificaciones internas, estado y bloqueo de autenticación.

## Limitaciones conocidas que requieren revisión

- Los formularios activos son Swing construidos por código; los ocho `.form` incluidos son esqueletos y no implementan todavía los flujos de negocio.
- La visualización de imágenes en el diagnóstico muestra el número y ruta, no miniaturas ampliables.
- La navegación CU-10→CU-03 para crear una afección nueva no conserva el formulario de diagnóstico; debe completarse.
- La selección de plantas para una afección es mediante IDs separados por comas, no un selector visual multiselección.
- El patrón MVC + DAO está parcialmente estructurado, pero aún debe refactorizarse para que Main delegue los flujos en servicios/DAO y formularios visuales.
- Los datos de las pantallas se actualizan al cambiar de pestaña; no todas las operaciones refrescan inmediatamente.
- CU-08 toma el primer lote de una especie al mostrar la advertencia, en lugar de permitir elegir explícitamente el lote.
- El arranque no fue probado con el JAR SQLite JDBC ni con NetBeans 31; solo se comprobó compilación Java 17 (compatible a nivel de sintaxis con 26).
- `Schema.java` crea un esquema compatible pero simplificado; para máxima integridad debe contrastarse con el SQL relacional aprobado.
- El código `code()` basado en conteos debe reemplazarse por un generador de códigos basado en ID para evitar colisiones tras borrados.

## Recomendación

Usar esta entrega como base de integración, ejecutar las pruebas de CU-01 a CU-12 y completar los puntos pendientes antes de evaluarla con la rúbrica.

## Estado real de la entrega revisada
Se han separado las clases de dominio en paquetes, incorporado DAO base y específicos, conexión SQLite, servicios iniciales, controlador base y formularios `.form` de esqueleto. Compila con JDK 17 (código fuente compatible con 26) y el esquema se ha probado con SQLite 3. No se ha probado la ejecución con JDBC ni NetBeans 31. No debe presentarse como versión final completamente validada.
