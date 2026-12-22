# Guía para explicar los conceptos de POO de la rúbrica

Este documento centraliza qué evidencia hay en el código para los títulos de la
rúbrica, por qué se modeló así y qué conviene explicar en la exposición. La
existencia de clases o comentarios demuestra el diseño escrito, pero no
sustituye que el concepto esté integrado en el flujo ejecutado.

## Evidencia por título

| Título de la rúbrica | Dónde mostrarlo | Qué significa y por qué se usa | Alcance real |
|---|---|---|---|
| **Aplicación de asociaciones** | [Schema.java](src/plantas/Schema.java), [PlantasJFrame.java](src/vista/PlantasJFrame.java), [PlagasJFrame.java](src/vista/PlagasJFrame.java), [LotesJFrame.java](src/vista/LotesJFrame.java), [PlantaAfeccion.java](src/modelo/catalogo/PlantaAfeccion.java), [LoteSiembra.java](src/modelo/cultivo/LoteSiembra.java) | Los datos se relacionan porque una afección puede corresponder a varias plantas, un lote tiene propietario y planta, y un avance pertenece a un lote. Las claves foráneas protegen esas relaciones; `PLANTA_AFECCION` es la tabla puente de la relación muchos-a-muchos. | **Aplicado en SQLite y en las consultas JDBC de los formularios.** Muchas clases Java conservan los identificadores relacionados en vez de referencias directas entre objetos. |
| **Aplicación de herencia** | [Usuario.java](src/modelo/usuario/Usuario.java), [PersonalTecnico.java](src/modelo/usuario/PersonalTecnico.java), [Administrador.java](src/modelo/usuario/Administrador.java), [Agronomo.java](src/modelo/usuario/Agronomo.java), [Agricultor.java](src/modelo/usuario/Agricultor.java) | Los roles comparten los datos y contratos de `Usuario`; `PersonalTecnico` agrupa administrador y agrónomo, y cada subtipo define sus permisos. | **La jerarquía se instancia después de autenticar** y participa en el control de pestañas. |
| **Aplicación de clases abstractas** | [Usuario.java](src/modelo/usuario/Usuario.java), [PersonalTecnico.java](src/modelo/usuario/PersonalTecnico.java) | `Usuario` obliga a los roles concretos a definir su rol y permisos; `PersonalTecnico` agrupa los dos roles técnicos. | **Los tipos concretos se crean en el inicio de sesión**; no se instancian directamente las clases abstractas. |
| **Aplicación interfaces** | [Autorizable.java](src/interfaces/Autorizable.java), [Usuario.java](src/modelo/usuario/Usuario.java), [Main.java](src/plantas/Main.java), [FormularioModal.java](src/vista/FormularioModal.java) | `Autorizable` define `tienePermiso()`. `Main` pregunta por ese contrato para montar las pestañas; los paneles modales también usan `FormularioModal`. | **La interfaz participa en la navegación real** y los permisos varían por subtipo. |
| **Aplicación de polimorfismo** | [Main.java](src/plantas/Main.java), [Autorizable.java](src/interfaces/Autorizable.java), los roles de usuario | `Main` consulta `tienePermiso()` por una referencia `Autorizable`; Java ejecuta la implementación del rol concreto autenticado. | **El resultado determina qué pestañas ve el usuario.** Los diálogos también usan despacho polimórfico mediante `FormularioModal`. |

## Explicación breve para la exposición

> El modelo separa los roles de usuario mediante herencia: los datos y contratos
> comunes están en `Usuario`, los roles técnicos comparten `PersonalTecnico` y
> cada rol concreto define sus permisos. Las asociaciones persistentes se
> expresan con claves foráneas; la relación de plantas y afecciones usa una
> tabla puente. Después del inicio de sesión, `Main` crea el subtipo concreto de
> `Usuario` y consulta `Autorizable.tienePermiso()` para elegir las pestañas.
> Cada rol responde de forma distinta a esa misma operación; ese es el
> polimorfismo aplicado en una función activa. `FormularioModal` es otro ejemplo
> de interfaz, usado por los diálogos.

## Recorrido recomendado del código

1. Abrir `Schema.java` y señalar las claves foráneas y `PLANTA_AFECCION`.
2. Abrir `PlantaAfeccion.java` para explicar la asociación en el modelo Java
   mediante IDs y compararla con la relación persistida.
3. Abrir `Usuario.java` y seguir la jerarquía a `PersonalTecnico`, `Agronomo`,
   `Administrador` y `Agricultor`.
4. Mostrar en `Usuario.java` los métodos abstractos y, en cada rol, sus
   implementaciones de `getRol()` y `tienePermiso()`.
5. Seguir desde `Auth.login()` en [`Main.java`](src/plantas/Main.java) la
   creación del subtipo y la llamada a `configurarPestanasPorPermisos()`.
6. Abrir [`Autorizable.java`](src/interfaces/Autorizable.java) y comparar las
   implementaciones de los roles; después, mostrar `FormularioModal` como
   segundo ejemplo de interfaz en los diálogos.

## Si preguntan por qué algunas relaciones usan IDs

La aplicación persiste con JDBC en una base relacional. En ese límite, los IDs
son las claves que conectan filas; las claves foráneas aseguran que el registro
relacionado exista. Esta representación funciona para las consultas actuales,
aunque no ofrece asociaciones directas entre objetos Java en todas las
entidades.

## Nota sobre el alcance de la rúbrica

El proyecto contiene evidencia para los cinco conceptos y comentarios en los
archivos señalados. La jerarquía de usuario y `Autorizable` controlan las
pestañas después de autenticar; `FormularioModal` se utiliza en los diálogos.
Este documento sirve como guía de explicación y distingue esas aplicaciones
activas de otros conceptos de POO.
