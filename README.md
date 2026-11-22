# Videojuegos y Torneos — Segundo avance

**Universidad Fidélitas**  
Programación Cliente/Servidor Concurrente  
Profesor: Jonathan Quesada Campos

## Descripción

Aplicación de escritorio en Java para gestionar videojuegos, torneos, inscripciones, partidas y resultados. Las interfaces se desarrollan con Swing y el diseñador de formularios de NetBeans.

En este avance se utiliza MySQL para guardar usuarios, videojuegos, torneos, inscripciones y partidas, incluido el ganador. Al iniciar, el programa carga los datos en una instancia compartida de `DatosSistema`; las ventanas trabajan con esas colecciones y los cambios implementados se guardan mediante JDBC y `PreparedStatement`.

La presentación se ajusta desde **Design / Properties** del GUI Builder. Los archivos `.form` deben conservarse junto con los `.java` para poder editar las pantallas en NetBeans. Se revisaron tamaños, colores, legibilidad y alineación de las etiquetas, manteniendo los nombres y eventos de los componentes.

## Requisitos

- JDK 21 o una versión posterior compatible con `maven.compiler.release=21`.
- Apache NetBeans con soporte para proyectos Maven y formularios Swing.
- MySQL Server disponible. MySQL Workbench se utiliza para ejecutar el script y consultar resultados.
- MySQL Connector/J 8.4.0, declarado como dependencia en `pom.xml`.

## Preparación de la base de datos

1. Iniciar MySQL Server y conectarse desde Workbench.
2. Para una instalación nueva, abrir y ejecutar `sql/VideojuegosTorneosDB.sql`.
3. El script crea `VideojuegosTorneosDB`, sus cinco tablas, cinco usuarios de demostración, el videojuego V001 y el torneo T001 abierto con dos plazas.
4. Configurar en `ConexionSQL.java` el servidor, puerto, base, usuario y contraseña correspondientes a la instalación local. No publicar contraseñas personales en el repositorio.

La conexión del proyecto apunta a `localhost:3306` y a la base `VideojuegosTorneosDB`. `CREATE TABLE IF NOT EXISTS` conserva las tablas existentes, pero no actualiza su estructura. Los `INSERT` de demostración están preparados para ejecutarse una sola vez sobre una instalación nueva; repetirlos en una base que ya contiene esos códigos produce errores de duplicados.

Conservar la base utilizada para las pruebas antes de preparar otra instalación. El script no incluye las inscripciones, partidas ni resultados generados durante las pruebas manuales.

## Ejecución

1. Abrir la carpeta del proyecto desde **File > Open Project** en NetBeans.
2. Verificar la configuración local de MySQL.
3. Compilar con **Build** y ejecutar con **Run Project**.
4. La entrada principal es `com.mycompany.proyectoavance1.ProyectoAvance1`.

La entrada principal activa el uso de MySQL y carga los datos en este orden: usuarios, videojuegos, torneos, inscripciones y partidas. Si alguna carga comunica un error, el programa muestra un aviso y detiene el arranque.

Los métodos `main` de Login, Registro, GestionTorneos y GestionCompetencia delegan en la entrada principal. Para abrir cada módulo se utiliza la navegación del programa después de iniciar sesión.

## Cuentas de demostración

Estas cuentas se crean al ejecutar el script inicial:

| Código | Nombre | Usuario | Clave | Rol |
| --- | --- | --- | --- | --- |
| U001 | Nelson Cardona | nelson | 123 | Participante |
| U002 | Administrador de prueba | admin | 123 | Administrador |
| U003 | Organizador de prueba | organizador | 123 | Organizador |
| U004 | Ana Prueba | ana | 123 | Participante |
| U005 | Bruno Prueba | bruno | 123 | Participante |

El registro público crea usuarios con rol Participante.

## Permisos

                         | Acción | Administrador | Organizador | Participante |
                                      | --- | --- | --- | --- |
| Consultar videojuegos                  | Sí | Sí | Sí |
| Agregar, editar y eliminar videojuegos | Sí | No | No |
| Consultar torneos                      | Sí | Sí | Sí |
| Agregar, editar y eliminar torneos     | Sí | Sí | No |
| Inscribir participantes en torneos     | Puede seleccionar participante | Puede seleccionar participante | Solo a sí mismo |
| Registrar partidas y guardar ganador   | Sí | Sí | No |
| Consultar partidas y resultados        | Todas las partidas | Todas las partidas | Solo sus partidas |

## Reglas implementadas

- Campos obligatorios y rechazo de códigos repetidos en las colecciones cargadas.
- Al editar un videojuego o torneo se conserva su código.
- Un videojuego asociado a torneos no se puede eliminar.
- El cupo de un torneo debe ser positivo y no puede reducirse por debajo de la cantidad de inscritos cargados.
- Un torneo con inscripciones o partidas no se puede eliminar.
- Las inscripciones requieren un torneo abierto, cupo disponible y ausencia de inscripción previa del mismo usuario en ese torneo.
- Los dos jugadores de una partida deben ser distintos y estar inscritos en el torneo seleccionado.
- La partida se crea sin ganador y se muestra como Pendiente.
- El ganador debe ser uno de los dos jugadores de la partida.
- El participante solo consulta las partidas en las que aparece como jugador.

## Prueba integrada sugerida

Realizar este recorrido en una instalación de demostración, usando códigos que todavía no existan:

1. Entrar con `admin / 123`, crear un videojuego y editar su nombre.
2. Crear un torneo Abierto, asociado a ese videojuego, con cupo de 2.
3. Intentar eliminar el videojuego asociado: debe rechazarse.
4. Desde Competencia, inscribir a Nelson y repetir su inscripción: el segundo intento debe rechazarse.
5. Inscribir a Ana e intentar inscribir a Bruno: debe rechazarse por cupo lleno.
6. Intentar reducir el cupo a 1 o eliminar el torneo: ambas acciones deben rechazarse.
7. Entrar como organizador, registrar una partida entre Nelson y Ana y asignar a Ana como ganadora.
8. Cerrar completamente el programa y ejecutarlo nuevamente. Entrar como Nelson y comprobar la partida y el resultado, con los controles de gestión deshabilitados.
9. Entrar como Bruno y comprobar que no aparece esa partida.
10. Crear otro torneo EnCurso o Finalizado e intentar una inscripción: debe rechazarse.

Para comprobar eliminación válida, crear un torneo sin inscripciones ni partidas y eliminarlo; después eliminar su videojuego si quedó sin torneos asociados.

## Verificación realizada y cierre de entrega

Durante la integración, Nelson reportó pruebas manuales satisfactorias del registro y acceso, permisos, CRUD, restricciones de inscripción y actividad del torneo, guardado del ganador y recuperación después de reiniciar. Se aportaron capturas de inscripciones y resultados en MySQL y de la consulta del participante.

Se comprobó la compilación de las 16 clases para Java 21 y la validez XML de los seis formularios, con sus eventos enlazados a métodos existentes. Esta comprobación no sustituye la ejecución de Build y Run Project desde la copia final.

También se ejecutó, según confirmación del usuario, una copia del script con una base separada, `VideojuegosTorneosDB_PruebaAvance2`, y se inició la aplicación con sus datos de demostración. La conexión de trabajo se restauró a `VideojuegosTorneosDB`. El nombre de la base de prueba no debe reemplazar al de la instalación normal en la configuración de entrega.

Antes de entregar:

1. Confirmar el cierre del recorrido en la base nueva: PFIN01 con Ana como ganadora, recuperación después de reiniciar y permisos del participante. La recuperación ya fue probada en la base de trabajo, pero ese resultado específico en la base nueva aún requiere confirmación.
2. Ejecutar Build y Run Project desde la copia que se entregará y comprobar que las pantallas completas son legibles con los tres roles.
3. Incluir el script SQL y los archivos `.java` y `.form`.
4. Incorporar el PDF actualizado con cambios, evidencias y cuadro de responsabilidades y porcentajes acordados por el grupo.

## Alcance de esta versión

Esta versión usa JDBC directamente; todavía no incorpora comunicación por sockets ni atención de clientes mediante Thread. Los ejemplos de RED, App10 y Hilos del profesor sirven como referencia para ese trabajo posterior, según el alcance solicitado para cada entrega.

Las comprobaciones que utilizan las colecciones cargadas no garantizan por sí solas evitar duplicados o exceso de cupo entre varias ejecuciones simultáneas. Las pruebas realizadas no se presentan como validación de concurrencia.

## Responsables de los módulos

| Integrante | Módulo asignado |
| --- | --- |
| Nelson Cardona Rocha | Usuarios, login, registro, menú principal, base común e integración |
| Gabriel Lizano Rodríguez | Videojuegos |
| Nicolás Gerardo Hernández Hernández | Torneos, estados y cupos |
| Aaron Josue Jiménez Sancho | Inscripciones, partidas y resultados |

Nelson realizó correcciones e integración guiada en módulos compartidos. El PDF del segundo avance debe distinguir la responsabilidad asignada de la participación efectiva, incluir los cambios y las evidencias, y registrar los porcentajes acordados por los cuatro integrantes.
