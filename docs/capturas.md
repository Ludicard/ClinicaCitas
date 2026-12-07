# Capturas de la Fase 4: verificación en la aplicación

## Cómo se obtuvieron

- Las tomó un programa Java con **Selenium 4** que maneja **Firefox 161 en modo headless** (1366×900, idioma `es-ES`) sobre la aplicación en ejecución (`http://localhost:8080/clinicacitas`, usuario `admin`). El programa está en [`herramientas/capturador/`](../herramientas/capturador/) y no forma parte de la aplicación.
- **Todos los datos de ejemplo se crearon por la interfaz de OpenXava** (formularios y listas desplegables), no con SQL. Después de cada guardado se registró el mensaje que muestra OpenXava. Los datos se comprobaron luego con consultas a HSQLDB (ver "Comprobaciones en la base de datos").
- Las capturas de detalle y de error son de página completa. Las de listas desplegables abiertas (18 y 19) son de la ventana visible.
- Todas las capturas se revisaron a mano después de generarlas.

Datos de ejemplo: especialidades Cardiología y Pediatría; usuarios `ana.lopez@correo.ec` (PACIENTE), `carlos.perez@clinica.ec` y `maria.ruiz@clinica.ec` (MEDICO) y `recepcion@clinica.ec` (RECEPCIONISTA); pacientes Ana María López Vera (vinculada a su usuario) y Jorge Andrade Mora (sin usuario); médicos Dr. Carlos Pérez (Cardiología) y Dra. María Ruiz (Pediatría); 2 horarios, 1 bloqueo, 3 citas y 1 registro de bitácora.

## Índice de capturas

| # | Archivo | Qué muestra | Requisito del diseño que verifica |
|---|---|---|---|
| 01 | `01_inicio.png` | Pantalla de bienvenida de la aplicación "Clinicacitas" con el botón "Iniciar sesión". | La aplicación OpenXava se generó y arranca (Fase 2). |
| 02 | `02_usuario_lista.png` | Listado de Usuario: correo, rol, estado y fecha de consentimiento de 4 usuarios. **No aparece la columna passwordHash.** | `passwordHash` no visible en listados. Los enums `Rol` y `EstadoUsuario` se muestran como valores. |
| 03 | `03_usuario_detalle.png` | Detalle del usuario `recepcion@clinica.ec` (rol RECEPCIONISTA): password enmascarado y colección **Bitácoras** con 1 registro. | Relación Usuario 1 a N Bitacora (`@OneToMany(mappedBy="usuario")`). `passwordHash` enmascarado (`@Password`). Recepcionista es un valor de `Rol`, no una entidad. |
| 04 | `04_paciente_lista.png` | Listado de Paciente: cédula, apellidos, nombres, teléfono y correo del usuario (vacío para el paciente sin usuario). | Entidad Paciente. `usuario` opcional (0..1). |
| 05 | `05_paciente_detalle.png` | Detalle de Ana María López Vera: campos obligatorios marcados con `*`, usuario elegido de la lista y colección **Citas** con 1 cita. | `@Required` en nombres, apellidos y cédula. Relación Paciente 0..1 a Usuario (`@OneToOne`). Relación Paciente 1 a N Cita. |
| 06 | `06_medico_lista.png` | Listado de Medico: nombres, especialidad, estado y correo del usuario. | Entidad Medico. Referencia a Especialidad y a Usuario. |
| 07 | `07_medico_detalle.png` | Detalle del Dr. Carlos Pérez: especialidad y usuario en listas desplegables, y las colecciones **Horarios** (2), **Bloqueos** (1) y **Citas** (1). | Medico N a 1 Especialidad (obligatorio). Medico 0..1 a Usuario. `@OneToMany(mappedBy="medico")` para Horario, Bloqueo y Cita. |
| 08 | `08_especialidad_lista.png` | Listado de Especialidad: Cardiología y Pediatría. La columna `estado` (boolean) muestra la palabra "Estado" en lugar de Sí/No. | Entidad Especialidad. Ver hallazgo F4 sobre el boolean. |
| 09 | `09_especialidad_detalle.png` | Detalle de Cardiología: `estado` como interruptor y colección **Médicos** con el Dr. Carlos Pérez. | `nombre` obligatorio. Relación Especialidad 1 a N Medico. |
| 10 | `10_horario_lista.png` | Listado de Horario: médico, día de la semana (1 y 3) y horas. | Entidad Horario. Referencia obligatoria a Medico. |
| 11 | `11_horario_detalle.png` | Detalle de un horario: médico, día de la semana y horas con selector de hora. | `LocalTime` para `horaInicio` y `horaFin` (editor de hora). `diaSemana` entre 1 y 7. |
| 12 | `12_bloqueo_lista.png` | Listado de Bloqueo: médico, inicio, fin y motivo ("Vacaciones de Navidad"). | Entidad Bloqueo. |
| 13 | `13_bloqueo_detalle.png` | Detalle del bloqueo: inicio y fin con fecha **y hora** (24/12/2026 08:00 a 26/12/2026 18:00). | **Discrepancia 1**: `inicio` y `fin` como `LocalDateTime`. |
| 14 | `14_cita_lista.png` | Listado de Cita: fecha y hora, paciente, médico y estado (2 citas). | Entidad Cita y enum `EstadoCita`. |
| 15 | `15_cita_detalle.png` | Detalle de una cita: paciente, médico, fecha y hora, estado y **Creada por usuario** (`recepcion@clinica.ec`). | Cita N a 1 Paciente y Medico (obligatorios). **Discrepancia 2**: `creadaPorUsuario` opcional. |
| 16 | `16_bitacora_lista.png` | Listado de Bitacora: fecha, correo del usuario, acción y detalle. | Entidad Bitacora (RNF-07). |
| 17 | `17_bitacora_detalle.png` | Detalle del registro de bitácora: usuario, acción, fecha y detalle como área de texto. | Bitacora N a 1 Usuario (obligatorio). |
| 18 | `18_cita_seleccion_paciente.png` | **Relación en uso.** Nueva Cita con la lista desplegable de **Paciente** abierta: "Andrade Mora Jorge" y "López Vera Ana María". | Cita N a 1 Paciente: se elige desde una lista (`@DescriptionsList`). |
| 19 | `19_cita_seleccion_medico.png` | **Relación en uso.** Paciente ya elegido y lista desplegable de **Médico** abierta: "Dr. Carlos Pérez" y "Dra. María Ruiz". | Cita N a 1 Medico: se elige desde una lista. |
| 20 | `20_cita_formulario_completo.png` | Formulario de la nueva cita completo antes de grabar: paciente, médico, 18/12/2026 11:00, PROGRAMADA y creada por `recepcion@clinica.ec`. | Las tres referencias de Cita funcionan juntas. |
| 21 | `21_cita_guardada.png` | Listado de Cita después de grabar: aparece la cita nueva (18/12/2026 11:00, López Vera, Dra. María Ruiz) y ahora hay 3 registros. OpenXava respondió "Cita creado/a satisfactoriamente". | La cita creada con la relación queda persistida. |
| 22 | `22_usuario_correo_repetido.png` | Intento de crear un usuario con `ana.lopez@correo.ec`, que ya existe. **Falla.** El mensaje de error es el nombre interno de la restricción: `ukhhpke604cqf41i0e64hndw4cu`. | `correo` único (`@Column(unique=true)`). Ver hallazgo F2 sobre el mensaje. |
| 23 | `23_usuario_obligatorio_vacio.png` | Intento de crear un usuario sin correo. **Falla** con "Es obligado que Correo en Usuario tenga valor" y el campo marcado en rojo. | `correo` obligatorio (`@Required`). |
| 24 | `24_cita_sin_paciente_ni_medico.png` | Intento de crear una cita sin paciente ni médico. **Falla** con dos mensajes: Paciente y Medico deben tener valor. | Referencias obligatorias de Cita (`@ManyToOne(optional=false) @Required`). |

## Comprobaciones en la base de datos

Después de las pruebas se consultó HSQLDB directamente:

- Tras la captura 22, cada correo aparece **una sola vez** en `USUARIO`: la restricción `UKHHPKE604CQF41I0E64HNDW4CU` de la tabla `USUARIO` rechazó el duplicado.
- `CITA` tiene 3 filas, con `PACIENTE_ID`, `MEDICO_ID` y `CREADA_POR_USUARIO_ID` apuntando a los registros correctos. La cita de Jorge Andrade no tiene `creadaPorUsuario` (opcional).
- `BLOQUEO.INICIO` y `FIN` guardan fecha y hora (`2026-12-24 08:00:00`, `2026-12-26 18:00:00`).
- Los `ID` son UUID de 32 caracteres hexadecimales (por ejemplo, `9807b064ae5947b39f7f8d2a29cbf4e5`).
- Los nombres con tilde se guardan correctamente (`Cardiología`, `Ana María`).

## Hallazgos de la verificación

- **F1. passwordHash viaja al navegador.** `@Password` solo enmascara el campo en pantalla. El valor guardado se envía en el HTML del formulario de detalle (atributo `value` del `<input type="password">`). Se comprobó buscando el texto de la contraseña de prueba en el código fuente de la página. Como en esta fase no se genera el hash (pregunta P1), lo que viaja es la contraseña en claro. La regla "no visible en formularios de consulta" se cumple a la vista, pero no en el contenido de la página. Solución en fases posteriores: no mostrar el campo en la vista de edición, usar una acción "cambiar contraseña" y guardar solo el hash.
- **F2. Mensaje de unicidad ilegible.** OpenXava muestra el nombre de la restricción generado por Hibernate (`ukhhpke604cqf41i0e64hndw4cu`) en lugar de un mensaje como "El correo ya está registrado" (CU-01 2a). Para mejorarlo: dar nombre a la restricción con `@Table(uniqueConstraints=@UniqueConstraint(name="usuario_correo_unico", ...))` y añadir su texto en `i18n/clinicacitas-messages_es.properties`, o validar antes de guardar.
- **F3. Letras acentuadas en las listas de referencias.** En las listas desplegables (`@DescriptionsList`), OpenXava muestra la letra que sigue a una vocal con tilde en mayúscula: "CardiologíA", "Ana MaríA", "Dra. MaríA Ruiz" (capturas 18 a 20). Los datos se guardan bien (comprobado en la base de datos) y los listados y detalles los muestran bien. Es un defecto de presentación del framework, no del diseño.
- **F4. El boolean de Especialidad.** En el listado, `estado = true` se muestra como la palabra "Estado" (captura 08), lo que es ambiguo. Refuerza la pregunta P6: usar un enum (ACTIVA/INACTIVA) como en Medico.
- **F5. `diaSemana` se muestra como número.** En el listado y en las colecciones aparece "1" o "3" sin el nombre del día, lo que refuerza la pregunta P7.
- **F6. Sin control por rol.** Todo se hizo con el usuario `admin` de OpenXava, que ve todos los módulos. Los usuarios de la entidad `Usuario` no pueden iniciar sesión: son datos, no cuentas del framework (discrepancia 3).
