# Requisitos del sistema

## Alcance y base de esta especificación

El sistema administra información de plantas medicinales, cultivos y solicitudes
de diagnóstico. Esta especificación describe el comportamiento que se observa en
la versión actual del código; no reemplaza una especificación original aprobada
por el curso. Los criterios de aceptación son verificaciones propuestas para
demostrar cada requisito.

## Actores y acceso

| Actor | Funciones disponibles |
|---|---|
| Administrador | Gestionar el catálogo de plantas y afecciones. |
| Agrónomo | Gestionar el catálogo, atender solicitudes de diagnóstico, pedir evidencia y consultar sus notificaciones. |
| Agricultor | Gestionar sus lotes y avances, consultar guías de cultivo, solicitar diagnósticos, consultar sus resultados y responder solicitudes de evidencia. También puede consultar sus notificaciones. |

Cada actor inicia sesión con una cuenta. La aplicación muestra las funciones
permitidas para el rol autenticado y las operaciones sobre lotes o solicitudes
deben restringirse al agricultor propietario.

## Requisitos funcionales

| ID | Caso | Requisito verificable |
|---|---|---|
| RF-01 | Acceso | El sistema debe autenticar usuarios por nombre de usuario y contraseña. En la creación inicial de cuentas, la contraseña debe tener al menos 8 caracteres y almacenarse como hash PBKDF2-HMAC-SHA256 con sal. Después de 3 intentos fallidos, la cuenta debe quedar bloqueada durante 5 minutos. |
| RF-02 | CU-01/CU-02: plantas | El administrador y el agrónomo deben poder registrar y modificar fichas de plantas con nombre común, nombre científico, propiedades medicinales, riego, luz, suelo y datos de cosecha, además de seleccionar partes aprovechables. No debe aceptarse una ficha incompleta ni un nombre científico duplicado. |
| RF-03 | CU-03/CU-04: afecciones | El administrador y el agrónomo deben poder registrar plagas o enfermedades con nombre, tipo, síntomas, tratamiento y una o más plantas asociadas. Deben poder consultar el catálogo por nombre. El tipo permitido es `PLAGA` o `ENFERMEDAD`. |
| RF-04 | CU-05: lotes | El agricultor debe poder registrar lotes propios vinculados a una planta y a una fecha de siembra. La fecha no puede ser futura y el nombre del lote debe ser único para ese agricultor. |
| RF-05 | CU-06: avances | El agricultor debe poder registrar avances de sus lotes, indicando fecha, altura promedio y etapa fenológica activa. La fecha debe estar entre la siembra y el día actual; la altura debe estar entre 0,1 y 500 cm. Puede adjuntar una fotografía. |
| RF-06 | CU-07/CU-08: guía y cosecha | El agricultor debe poder consultar para una planta el riego, luz, suelo y recomendaciones de cosecha. Al seleccionar un lote que aún no está en la etapa de cosecha, el sistema debe advertirlo y mostrar su etapa actual, si existe. |
| RF-07 | CU-09: solicitar diagnóstico | El agricultor debe poder solicitar un diagnóstico para uno de sus lotes, describir síntomas y adjuntar de 1 a 5 fotografías. Los síntomas deben tener entre 10 y 500 caracteres. Solo se permite una solicitud `PENDIENTE` por lote. |
| RF-08 | CU-10: emitir diagnóstico | El agrónomo debe poder consultar solicitudes pendientes, seleccionar una afección asociada a la planta del lote e ingresar diagnóstico y tratamiento, cada uno de 10 a 1000 caracteres. Al confirmar, la solicitud debe pasar a `DIAGNOSTICADA` y el agricultor debe recibir una notificación. |
| RF-09 | CU-11: pedir evidencia | El agrónomo debe poder pedir información adicional para una solicitud pendiente mediante una nota de 10 a 300 caracteres. La solicitud debe pasar a `REQUIERE_INFORMACION` y el agricultor debe recibir la nota como notificación. |
| RF-10 | CU-12: consultar y responder | El agricultor debe poder consultar solo sus solicitudes y sus resultados. Si una solicitud requiere información, puede responder con un comentario opcional y de 1 a 5 fotografías. Al guardar la respuesta, el estado debe volver a `PENDIENTE` y los agrónomos deben recibir una notificación. |
| RF-11 | Notificaciones | El agrónomo y el agricultor deben poder consultar las notificaciones destinadas a su propia cuenta y marcar como leídas las que aún no lo estén. El administrador no debe tener acceso a esta pestaña. |

### Reglas para fotografías

- Los formatos permitidos son JPG, JPEG y PNG.
- Cada archivo debe tener un tamaño mayor que cero y no superar 5 MB.
- Las fotografías de avances son opcionales; se admite como máximo una por avance.
- Las solicitudes de diagnóstico y las respuestas de evidencia requieren entre 1 y 5 fotografías.

### Validaciones principales

- Nombre común de planta: 3–50 caracteres; nombre científico: formato de género y especie.
- Propiedades medicinales: 10–500 caracteres; los campos descriptivos de cultivo: 5–200 caracteres.
- Debe seleccionarse al menos una parte aprovechable válida para la planta.
- Nombre de afección: 3–60 caracteres; síntomas y tratamiento sugerido: 10–500 caracteres.
- Nombre de lote: 3–50 caracteres.

## Requisitos no funcionales y restricciones técnicas

| ID | Requisito |
|---|---|
| RNF-01 | La aplicación debe ejecutarse como aplicación de escritorio Java Swing y compilarse con Ant. El código fuente está configurado para Java 17 o posterior. |
| RNF-02 | Los datos deben persistirse en SQLite mediante JDBC. La conexión debe habilitar las claves foráneas. |
| RNF-03 | Las operaciones que cambian conjuntamente datos relacionados deben mantener consistencia; en particular, solicitudes, fotografías, respuestas y notificaciones deben guardarse con transacciones. |
| RNF-04 | Las fotografías deben copiarse a las carpetas locales de imágenes y almacenarse en la base de datos mediante rutas relativas. |
| RNF-05 | La interfaz y los mensajes de validación deben estar en español y permitir identificar errores de entrada o de persistencia. |

## Criterios de aceptación sugeridos

1. Al iniciar sesión con cada rol, solo aparecen sus funciones permitidas; el administrador no ve Notificaciones.
2. No se guarda una planta con campos obligatorios incompletos, partes vacías o nombre científico duplicado.
3. Una afección se guarda asociada a las plantas seleccionadas y puede encontrarse por nombre.
4. Un agricultor no puede consultar ni registrar avances en lotes ajenos; una fecha futura o altura fuera de rango se rechaza.
5. No se guarda una segunda solicitud pendiente para el mismo lote; formatos, tamaño y cantidad de fotografías se validan.
6. Un agrónomo solo puede emitir diagnóstico para una solicitud pendiente y una afección asociada a la planta; el cambio de estado y la notificación deben quedar persistidos juntos.
7. Una solicitud de evidencia debe guardar la nota, cambiar el estado y notificar al agricultor; una respuesta debe guardar fotos/comentario, regresar a pendiente y notificar a los agrónomos.
8. Las notificaciones y solicitudes de cada agricultor deben estar aisladas por usuario; marcar una notificación como leída no debe modificar las de otra cuenta.

## Límites conocidos del alcance actual

- El diagnóstico permite elegir afecciones ya asociadas a la planta; desde esa pantalla no se crea una afección nueva.
- En la revisión de solicitudes se informa la cantidad y ubicación de las fotografías, pero no se muestran miniaturas dentro de la aplicación.
- Esta especificación refleja el comportamiento actual y debe contrastarse con los requisitos originales del curso antes de considerarse definitiva.
