# Mapeo del diseño a OpenXava: ClinicaCitas

Este documento traduce el modelo de dominio (diagrama de clases y diagrama ER) a clases Java con anotaciones JPA y OpenXava.

**Fuentes usadas.** En esta fase se usó el resumen del modelo de dominio de `CLAUDE.md`, que reúne el diagrama de clases y el ER, y se contrastó con el SRS (`SRS_ClinicaCitas.docx`). Los archivos de los diagramas no estaban en la carpeta de trabajo, así que **no se pudieron revisar directamente**. Si el equipo encuentra diferencias con los diagramas originales, deben corregirse aquí.

**Paquetes previstos.** Entidades en `com.clinicacitas.model` y enumeraciones en el mismo paquete (los nombres definitivos se confirman en la Fase 2, según el archetype).

## 1. Decisiones generales

| Tema | Decisión | Motivo |
|---|---|---|
| Clave primaria UUID | `String id` con `@Id @Hidden @GeneratedValue(generator="system-uuid") @GenericGenerator(name="system-uuid", strategy="uuid") @Column(length=32)` | Es el patrón que documenta OpenXava (la clase base `Identifiable` usa este mismo patrón). Hibernate genera un UUID de 32 caracteres hexadecimales sin guiones. Se confirma o ajusta en la Fase 3 según la versión instalada (ver sección 5). |
| Enumeraciones | `@Enumerated(EnumType.STRING)` | OpenXava/JPA guardan el ordinal por defecto. Con el nombre del valor, los datos no se rompen si cambia el orden de los valores, que todavía están "por confirmar". |
| Obligatorio | `@Required` (OpenXava) | Lo pide la tarea. OpenXava lo valida al guardar y marca el campo en la interfaz. |
| Único | `@Column(unique=true)` | Genera la restricción `UNIQUE` en la base de datos. El error aparece al guardar. |
| Nombres | Clases y atributos en español, sin tildes (`Medico`, `Bitacora`, `diaSemana`) | Los identificadores Java admiten tildes, pero el diagrama ya usa la forma sin tilde y así se evitan problemas de codificación en las tablas. |
| Recepcionista / Administrador | **No son entidades.** Son valores de `Rol`. | El SRS no les asigna atributos propios (CLAUDE.md). |

## 2. Enumeraciones

| Enumeración | Valores | Fuente | Observaciones |
|---|---|---|---|
| `Rol` | PACIENTE, RECEPCIONISTA, MEDICO, ADMINISTRADOR | Propuesto | Coincide con los actores del SRS (sección de usuarios y CU). **Confirmar con el equipo.** |
| `EstadoUsuario` | ACTIVO, INACTIVO | Propuesto | **Confirmar.** El SRS (RF de autenticación) habla de bloquear el acceso 15 minutos tras 5 intentos; ver pregunta P3. |
| `EstadoMedico` | ACTIVO, INACTIVO | Propuesto | **Confirmar.** CU-11 habla de "desactivar médicos", lo que encaja con INACTIVO. |
| `EstadoCita` | PROGRAMADA, ATENDIDA, NO_ASISTIDA, CANCELADA | SRS | Definido en CU-04, CU-05 y CU-07. No hay estado "Reprogramada": reprogramar cambia `fechaHora` y queda en la bitácora (CU-04). |

## 3. Entidades, atributos y anotaciones

### Usuario

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | `@Id @Hidden @GeneratedValue @GenericGenerator @Column(length=32)` | UUID (sección 1). |
| correo | `String` | `@Column(length=100, unique=true) @Required` | Único (RF de registro, CU-01 2a). Podría añadirse `@Stereotype("EMAIL")` para validar el formato; se deja como opción porque el diagrama no lo pide. |
| passwordHash | `String` | `@Column(length=100) @Required @Stereotype("PASSWORD")` y excluido de `@Tab(properties=...)` | **No visible en listados ni en la vista de consulta.** `@Hidden` no sirve porque el campo es obligatorio y entonces no se podría dar de alta un usuario desde el formulario. Por eso: (a) `@Tab` lo deja fuera del listado; (b) el estereotipo PASSWORD lo enmascara en el formulario de edición; (c) una vista `@View(name="Consulta")` lo excluye. En esta fase se guarda el texto tal como se escribe, sin generar el hash (ver P1). |
| rol | `Rol` | `@Enumerated(STRING) @Column(length=20) @Required` | |
| estado | `EstadoUsuario` | `@Enumerated(STRING) @Column(length=20) @Required` | |
| consentimientoFecha | `LocalDateTime` | (ninguna) | LOPDP, RNF-16. Opcional en el diagrama, aunque CU-01 3a dice que sin consentimiento no se completa el registro (ver P2). |
| bitacoras | `Collection<Bitacora>` | `@OneToMany(mappedBy="usuario") @ListProperties(...)` | Relación 1 a N del diagrama. |

Relación con Paciente y Medico: **unidireccional desde Paciente/Medico** (la FK está en ellos). No se agrega `@OneToOne(mappedBy)` en Usuario porque el lado inverso de un uno a uno en Hibernate se carga siempre de forma anticipada y no lo pide la tarea. Si el equipo quiere navegar de Usuario a su perfil, se puede añadir después.

### Paciente

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | UUID | |
| nombres | `String` | `@Column(length=80) @Required` | |
| apellidos | `String` | `@Column(length=80) @Required` | CU-01 solo pide "nombres" (P4). |
| cedula | `String` | `@Column(length=10, unique=true) @Required` | Cédula ecuatoriana: 10 dígitos. El algoritmo de verificación (módulo 10) no se implementa en esta fase. |
| telefono | `String` | `@Column(length=15)` | Opcional. |
| usuario | `Usuario` | `@OneToOne(optional=true) @JoinColumn(name="usuario_id", unique=true) @DescriptionsList(descriptionProperties="correo")` | 0..1 y único: un usuario tiene como máximo un perfil de paciente. |
| citas | `Collection<Cita>` | `@OneToMany(mappedBy="paciente")` | Relación 1 a N del diagrama (historial, CU-09). |

### Medico

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | UUID | |
| nombres | `String` | `@Column(length=120) @Required` | El diagrama no tiene `apellidos` para el médico (P5). |
| estado | `EstadoMedico` | `@Enumerated(STRING) @Column(length=20) @Required` | |
| usuario | `Usuario` | `@OneToOne(optional=true) @JoinColumn(name="usuario_id", unique=true) @DescriptionsList(descriptionProperties="correo")` | 0..1 y único. |
| especialidad | `Especialidad` | `@ManyToOne(optional=false) @Required @DescriptionsList(descriptionProperties="nombre")` | N a 1, obligatorio. |
| horarios | `Collection<Horario>` | `@OneToMany(mappedBy="medico")` | |
| bloqueos | `Collection<Bloqueo>` | `@OneToMany(mappedBy="medico")` | |
| citas | `Collection<Cita>` | `@OneToMany(mappedBy="medico")` | |

### Especialidad

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | UUID | |
| nombre | `String` | `@Column(length=80, unique=true) @Required` | Único. |
| estado | `boolean` | (ninguna) | El diagrama usa `boolean` aquí y un enum en Medico (P6). OpenXava lo muestra como casilla. |
| medicos | `Collection<Medico>` | `@OneToMany(mappedBy="especialidad")` | Relación 1 a N del diagrama. |

### Horario

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | UUID | |
| medico | `Medico` | `@ManyToOne(optional=false) @Required @DescriptionsList(descriptionProperties="nombres")` | |
| diaSemana | `int` | `@Min(1) @Max(7)` (Bean Validation) | El rango 1 a 7 está en el diseño. Falta definir si 1 = lunes (ISO 8601) o 1 = domingo (P7). |
| horaInicio | `LocalTime` | `@Required` | Hay que comprobar en la Fase 3 que la versión de OpenXava tenga un editor para `LocalTime`. |
| horaFin | `LocalTime` | `@Required` | La regla `horaInicio < horaFin` no está en el diagrama. Se anota como pendiente (P8). |

### Bloqueo

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | UUID | |
| medico | `Medico` | `@ManyToOne(optional=false) @Required @DescriptionsList` | |
| inicio | `LocalDateTime` | `@Required` | **Discrepancia 1.** En el ER es `fecha_inicio`. |
| fin | `LocalDateTime` | `@Required` | **Discrepancia 1.** En el ER es `fecha_fin`. `inicio < fin` no se valida (P8). |
| motivo | `String` | `@Column(length=200)` | Opcional. |

### Cita

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | UUID | |
| paciente | `Paciente` | `@ManyToOne(optional=false) @Required @DescriptionsList(descriptionProperties="apellidos, nombres")` | Se elige desde una lista desplegable. |
| medico | `Medico` | `@ManyToOne(optional=false) @Required @DescriptionsList(descriptionProperties="nombres")` | Se elige desde una lista desplegable. |
| fechaHora | `LocalDateTime` | `@Required` | Ver regla de doble reserva (discrepancia 4). |
| estado | `EstadoCita` | `@Enumerated(STRING) @Column(length=20) @Required` | |
| creadaPorUsuario | `Usuario` | `@ManyToOne(optional=true) @JoinColumn(name="creada_por_usuario_id") @DescriptionsList(descriptionProperties="correo")` | **Discrepancia 2.** Opcional. |

### Bitacora

| Atributo | Tipo Java | Anotaciones | Observaciones |
|---|---|---|---|
| id | `String` | UUID | |
| usuario | `Usuario` | `@ManyToOne(optional=false) @Required @DescriptionsList(descriptionProperties="correo")` | Obligatorio (P9). |
| accion | `String` | `@Column(length=60) @Required` | |
| fecha | `LocalDateTime` | `@Required` | |
| detalle | `String` | `@Column(length=500)` | Opcional. Podría usar `@Stereotype("MEMO")` como área de texto. |

## 4. Reglas de integridad

| Regla | Cómo se implementa en esta fase | Estado |
|---|---|---|
| `correo` único | `@Column(unique=true)` en Usuario | Implementado por la base de datos. |
| `cedula` única | `@Column(unique=true)` en Paciente | Implementado por la base de datos. |
| `nombre` de Especialidad único | `@Column(unique=true)` | Implementado por la base de datos. |
| Un usuario tiene como máximo un perfil de paciente | `@OneToOne` + `@JoinColumn(unique=true)` en `Paciente.usuario` | Implementado por la base de datos. |
| Un usuario tiene como máximo un perfil de médico | `@OneToOne` + `@JoinColumn(unique=true)` en `Medico.usuario` | Implementado por la base de datos. |
| No hay dos citas **activas** con el mismo médico y `fechaHora` | **No se implementa.** | Limitación (discrepancia 4). |

## 5. Discrepancias conocidas

| # | Discrepancia | Decisión en esta fase | Cómo se registra |
|---|---|---|---|
| 1 | **Bloqueo:** el diagrama de clases usa `datetime` para `inicio` y `fin`; el ER usa `fecha_inicio` y `fecha_fin`. | `LocalDateTime inicio` y `LocalDateTime fin` (nombres del diagrama de clases). Las columnas quedan como `inicio` y `fin`; si se quiere seguir el ER, basta con `@Column(name="fecha_inicio")`. | Hallazgo. Además, CU-06 dice "fecha, horas y motivo", lo que encaja con fecha y hora. |
| 2 | **Cita.creadaPorUsuario** está en el ER y no en el diagrama de clases. | Se incluye en la entidad como `@ManyToOne` opcional hacia Usuario. | Diferencia entre diagramas. Tiene sentido por CU-03/RF de agendar a nombre de un paciente (recepcionista). |
| 3 | **Recepcionista y Administrador** no tienen pantallas propias en OpenXava, y el framework no genera la seguridad por rol. | Solo existen como valores de `Rol`. Todos los módulos son visibles para cualquiera que entre. | Sorpresa de la traducción. RNF-06 (control de acceso por rol) queda **sin cubrir** en esta fase. |
| 4 | **Índice único parcial** para la regla de doble reserva (`UNIQUE (medico_id, fecha_hora) WHERE estado <> 'CANCELADA'`): no se puede expresar con anotaciones JPA ni OpenXava. | No se implementa. Un `@UniqueConstraint(medico_id, fechaHora)` total sería incorrecto, porque impediría volver a reservar un horario cuya cita se canceló (CU-05 lo libera). | Limitación. En fases posteriores hará falta un script SQL (índice parcial en PostgreSQL) o una validación en la capa de servicio, que además debe resistir concurrencia (RNF-08). |

## 6. Preguntas abiertas para el equipo (atributos o reglas que faltan)

No se inventa nada: estos puntos quedan como preguntas.

- **P1.** `passwordHash`: ¿qué algoritmo (BCrypt, Argon2)? En esta fase OpenXava guarda el texto tal como se escribe; generar el hash es lógica de negocio pendiente.
- **P2.** `consentimientoFecha` es opcional en el modelo, pero CU-01 3a dice que sin consentimiento no se completa el registro. ¿Debe ser obligatorio para el rol PACIENTE? (Es una regla condicional que no se expresa con `@Required`.)
- **P3.** El RF de autenticación pide bloquear el acceso 15 minutos tras 5 intentos fallidos. El modelo no tiene atributos para eso (por ejemplo, `intentosFallidos` o `bloqueadoHasta`). ¿Se agregan o se resuelven en memoria o en la capa de seguridad?
- **P4.** CU-01 y el RF de registro piden "nombres, cédula, correo, teléfono y contraseña", sin apellidos; el modelo de Paciente sí tiene `apellidos`. Confirmar.
- **P5.** `Medico` tiene `nombres` pero no `apellidos`, a diferencia de `Paciente`. ¿Es intencional?
- **P6.** `Especialidad.estado` es `boolean`, mientras que `Medico.estado` es una enumeración. ¿Se unifica el criterio?
- **P7.** `Horario.diaSemana` (1 a 7): ¿1 = lunes (ISO, igual que `java.time.DayOfWeek`) o 1 = domingo?
- **P8.** Faltan reglas de coherencia temporal: `horaInicio < horaFin`, `inicio < fin` en Bloqueo y que los horarios de un médico no se solapen. ¿Se agregan como restricciones del diseño?
- **P9.** `Bitacora.usuario` es obligatorio, pero algunas acciones no tienen un usuario autenticado: el envío automático de recordatorios (CU-08) y los intentos de inicio de sesión fallidos con un correo inexistente (RNF-07). ¿Debe ser opcional o se usa un usuario "SISTEMA"?
- **P10.** No hay ningún atributo para marcar que el recordatorio de 24 horas ya se envió (CU-08). Sin él, el proceso podría enviar el mismo recordatorio dos veces.
- **P11.** El SRS menciona "vacaciones" (CU-06). ¿Se representan como un `Bloqueo` de varios días o hace falta un tipo de bloqueo?
