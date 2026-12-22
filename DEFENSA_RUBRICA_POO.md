# Guía para explicar los conceptos de POO de la rúbrica

Este documento centraliza qué evidencia hay en el código para los títulos de la
rúbrica, por qué se modeló así y qué conviene explicar en la exposición. La
existencia de clases o comentarios demuestra el diseño escrito, pero no
sustituye que el concepto esté integrado en el flujo ejecutado.

## Evidencia por título

| Título de la rúbrica | Dónde mostrarlo | Qué significa y por qué se usa | Alcance real |
|---|---|---|---|
| **Aplicación de asociaciones** | [Schema.java](src/plantas/Schema.java), [PlantasJFrame.java](src/vista/PlantasJFrame.java), [PlagasJFrame.java](src/vista/PlagasJFrame.java), [LotesJFrame.java](src/vista/LotesJFrame.java), [PlantaAfeccion.java](src/modelo/catalogo/PlantaAfeccion.java), [LoteSiembra.java](src/modelo/cultivo/LoteSiembra.java) | Los datos se relacionan porque una afección puede corresponder a varias plantas, un lote tiene propietario y planta, y un avance pertenece a un lote. Las claves foráneas protegen esas relaciones; `PLANTA_AFECCION` es la tabla puente de la relación muchos-a-muchos. | **Aplicado en SQLite y en las consultas JDBC de los formularios.** Muchas clases Java conservan los identificadores relacionados en vez de referencias directas entre objetos. |
| **Aplicación de herencia** | [Usuario.java](src/modelo/usuario/Usuario.java), [PersonalTecnico.java](src/modelo/usuario/PersonalTecnico.java), [Administrador.java](src/modelo/usuario/Administrador.java), [Agronomo.java](src/modelo/usuario/Agronomo.java), [Agricultor.java](src/modelo/usuario/Agricultor.java) | Los roles comparten datos y contratos de usuario. `PersonalTecnico` agrupa lo común a administrador y agrónomo, mientras cada subclase expresa su rol y permisos. Así se evita repetir la definición común. | **La jerarquía está declarada en el modelo.** El inicio de sesión activo guarda el rol como texto y todavía no crea instancias de estas subclases. |
| **Aplicación de clases abstractas** | [Usuario.java](src/modelo/usuario/Usuario.java), [PersonalTecnico.java](src/modelo/usuario/PersonalTecnico.java) | Una clase abstracta representa una base incompleta que no debe instanciarse directamente. `Usuario` obliga a los roles concretos a definir su rol y permisos; `PersonalTecnico` comparte comportamiento técnico. | **`Usuario` y `PersonalTecnico` forman la jerarquía de dominio.** La jerarquía de usuarios aún no se usa en el inicio de sesión. |
| **Aplicación interfaces** | [FormularioModal.java](src/vista/FormularioModal.java), [DialogoPersonalizado.java](src/vista/DialogoPersonalizado.java), [RegistrarAvanceJPanel.java](src/vista/RegistrarAvanceJPanel.java) | `FormularioModal` define la operación `conectarAcciones()`. El diálogo trabaja con esa interfaz y no necesita conocer la clase concreta del panel que recibe. | **Se usa en los diálogos de la aplicación** para conectar las acciones Aceptar y Cancelar. |
| **Aplicación de polimorfismo** | [FormularioModal.java](src/vista/FormularioModal.java), [DialogoPersonalizado.java](src/vista/DialogoPersonalizado.java), los paneles modales | `DialogoPersonalizado` invoca `conectarAcciones()` mediante una referencia `FormularioModal`; cada panel que implementa el contrato aporta su propio comportamiento. | **Se usa en tiempo de ejecución en los diálogos.** La jerarquía de [Usuario.java](src/modelo/usuario/Usuario.java) tiene sobrescrituras, pero [Main.java](src/plantas/Main.java) todavía navega comparando el rol como texto. |

## Explicación breve para la exposición

> El modelo separa los roles de usuario mediante herencia: los datos y contratos
> comunes están en `Usuario`, los roles técnicos comparten `PersonalTecnico` y
> cada rol concreto define sus permisos. Las asociaciones persistentes se
> expresan con claves foráneas; la relación de plantas y afecciones usa una
> tabla puente. Los paneles modales implementan `FormularioModal`, que permite
> al diálogo común conectar Aceptar y Cancelar sin conocer la clase concreta.
> La jerarquía de roles tiene sobrescrituras, aunque el inicio de sesión aún
> controla la navegación mediante el texto del rol.

## Recorrido recomendado del código

1. Abrir `Schema.java` y señalar las claves foráneas y `PLANTA_AFECCION`.
2. Abrir `PlantaAfeccion.java` para explicar la asociación en el modelo Java
   mediante IDs y compararla con la relación persistida.
3. Abrir `Usuario.java` y seguir la jerarquía a `PersonalTecnico`, `Agronomo`,
   `Administrador` y `Agricultor`.
4. Mostrar en `Usuario.java` los métodos abstractos y, en cada rol, sus
   implementaciones de `getRol()` y `tienePermiso()`.
5. Abrir [`FormularioModal.java`](src/vista/FormularioModal.java),
   [`DialogoPersonalizado.java`](src/vista/DialogoPersonalizado.java)
   y [`RegistrarAvanceJPanel.java`](src/vista/RegistrarAvanceJPanel.java) para
   mostrar el contrato y su uso real en los diálogos.
6. Reconocer que `Main` aún usa cadenas para el rol; la jerarquía de usuarios
   no controla todavía la navegación. Es mejor explicar esta limitación que
   afirmar una integración que el programa aún no realiza.

## Si preguntan por qué algunas relaciones usan IDs

La aplicación persiste con JDBC en una base relacional. En ese límite, los IDs
son las claves que conectan filas; las claves foráneas aseguran que el registro
relacionado exista. Esta representación funciona para las consultas actuales,
aunque no ofrece asociaciones directas entre objetos Java en todas las
entidades.

## Nota sobre el alcance de la rúbrica

El proyecto contiene evidencia para los cinco conceptos y comentarios en los
archivos señalados. La interfaz `FormularioModal` sí participa en los diálogos;
para afirmar que la herencia y las clases abstractas de usuario se **aplican de
extremo a extremo**, habría que integrar la jerarquía de `Usuario` en la
autenticación y navegación. Este documento sirve como guía de explicación, no
como afirmación de que todos los criterios ya alcanzaron su nivel máximo.
