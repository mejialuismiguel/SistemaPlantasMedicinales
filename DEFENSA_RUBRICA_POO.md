# Guía para explicar los conceptos de POO de la rúbrica

Este documento centraliza qué evidencia hay en el código para los títulos de la
rúbrica, por qué se modeló así y qué conviene explicar en la exposición. La
existencia de clases o comentarios demuestra el diseño escrito, pero no
sustituye que el concepto esté integrado en el flujo ejecutado.

## Evidencia por título

| Título de la rúbrica | Dónde mostrarlo | Qué significa y por qué se usa | Alcance real |
|---|---|---|---|
| **Aplicación de asociaciones** | [Schema.java](src/plantas/Schema.java), [PlantaAfeccion.java](src/modelo/catalogo/PlantaAfeccion.java), [AfeccionDAO.java](src/dao/AfeccionDAO.java), [LoteSiembra.java](src/modelo/cultivo/LoteSiembra.java) | Los datos se relacionan porque una afección puede corresponder a varias plantas, un lote tiene propietario y planta, y un avance pertenece a un lote. Las claves foráneas protegen esas relaciones; `PLANTA_AFECCION` es la tabla puente de la relación muchos-a-muchos. | **Aplicado en SQLite y en las consultas DAO.** Muchas clases Java conservan los identificadores relacionados en vez de referencias directas entre objetos. |
| **Aplicación de herencia** | [Usuario.java](src/modelo/usuario/Usuario.java), [PersonalTecnico.java](src/modelo/usuario/PersonalTecnico.java), [Administrador.java](src/modelo/usuario/Administrador.java), [Agronomo.java](src/modelo/usuario/Agronomo.java), [Agricultor.java](src/modelo/usuario/Agricultor.java) | Los roles comparten datos y contratos de usuario. `PersonalTecnico` agrupa lo común a administrador y agrónomo, mientras cada subclase expresa su rol y permisos. Así se evita repetir la definición común. | **La jerarquía está declarada en el modelo.** El inicio de sesión activo guarda el rol como texto y todavía no crea instancias de estas subclases. |
| **Aplicación de clases abstractas** | [Usuario.java](src/modelo/usuario/Usuario.java), [PersonalTecnico.java](src/modelo/usuario/PersonalTecnico.java), [ControladorBase.java](src/controlador/ControladorBase.java) | Una clase abstracta representa una base incompleta que no debe instanciarse directamente. `Usuario` obliga a los roles concretos a definir su rol y permisos; `PersonalTecnico` comparte comportamiento técnico. | **`Usuario` y `PersonalTecnico` forman la jerarquía de dominio.** `ControladorBase` también es abstracta, pero no tiene subclases activas. La jerarquía de usuarios aún no se usa en el inicio de sesión. |
| **Aplicación interfaces** | [Validable.java](src/interfaces/Validable.java), [PlantaMedicinal.java](src/modelo/catalogo/PlantaMedicinal.java), [PlagaEnfermedad.java](src/modelo/catalogo/PlagaEnfermedad.java), [ServicioValidacion.java](src/servicios/ServicioValidacion.java) | `Validable` define una operación común para revisar datos. Diferentes entidades implementan `validar()` y `ServicioValidacion` recibe el tipo de interfaz, sin necesitar conocer la clase específica. Esto reduce la dependencia del código que solicita la validación. | **El contrato y sus implementaciones existen.** `ServicioValidacion` no está conectado a los flujos principales; los servicios activos aplican sus validaciones directamente. |
| **Aplicación de polimorfismo** | [Usuario.java](src/modelo/usuario/Usuario.java), [Agricultor.java](src/modelo/usuario/Agricultor.java), [Agronomo.java](src/modelo/usuario/Agronomo.java), [Administrador.java](src/modelo/usuario/Administrador.java), [ServicioValidacion.java](src/servicios/ServicioValidacion.java) | Las subclases sobrescriben `getRol()` y `tienePermiso()`. Si se llama a esos métodos mediante una referencia de tipo `Usuario`, Java ejecuta la versión de la clase concreta. También se puede llamar a `validar()` mediante una referencia `Validable`. | **Las sobrescrituras están implementadas en el modelo.** La navegación de [Main.java](src/plantas/Main.java) compara el rol como texto; por eso todavía no usa el polimorfismo de la jerarquía para controlar las pestañas. |

## Explicación breve para la exposición

> El modelo separa los roles de usuario mediante herencia: los datos y contratos
> comunes están en `Usuario`, los roles técnicos comparten `PersonalTecnico` y
> cada rol concreto define sus permisos. Las asociaciones persistentes se
> expresan con claves foráneas; la relación de plantas y afecciones usa una
> tabla puente. También hay un contrato `Validable` y sobrescrituras que
> permiten validación y comportamiento polimórficos. Algunas de estas
> abstracciones todavía no están conectadas al flujo de autenticación y
> validación principal, lo que queda identificado como trabajo pendiente.

## Recorrido recomendado del código

1. Abrir `Schema.java` y señalar las claves foráneas y `PLANTA_AFECCION`.
2. Abrir `PlantaAfeccion.java` para explicar la asociación en el modelo Java
   mediante IDs y compararla con la relación persistida.
3. Abrir `Usuario.java` y seguir la jerarquía a `PersonalTecnico`, `Agronomo`,
   `Administrador` y `Agricultor`.
4. Mostrar en `Usuario.java` los métodos abstractos y, en cada rol, sus
   implementaciones de `getRol()` y `tienePermiso()`.
5. Abrir `Validable.java`, una entidad que implementa la interfaz y
   `ServicioValidacion.java` para explicar el contrato común.
6. Reconocer que `Main` aún usa cadenas para el rol y que `ServicioValidacion`
   no participa en los flujos activos. Es mejor explicar esta limitación que
   afirmar una integración que el programa todavía no realiza.

## Si preguntan por qué algunas relaciones usan IDs

La aplicación persiste con JDBC en una base relacional. En ese límite, los IDs
son las claves que conectan filas; las claves foráneas aseguran que el registro
relacionado exista. Esta representación funciona para las consultas actuales,
aunque no ofrece asociaciones directas entre objetos Java en todas las
entidades.

## Nota sobre el alcance de la rúbrica

El proyecto contiene evidencia para los cinco conceptos y comentarios en los
archivos señalados. Sin embargo, para afirmar que herencia, clases abstractas,
interfaces y polimorfismo se **aplican de extremo a extremo**, habría que
integrar la jerarquía de `Usuario` en la autenticación y usar `Validable` en los
servicios activos. Este documento sirve como guía de explicación, no como
afirmación de que todos los criterios ya alcanzaron su nivel máximo.
