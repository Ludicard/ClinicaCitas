---
title: "ClinicaCitas: informe de avance de la primera fase de implementación"
subtitle: "P3-TA1, Proyecto 6: del diseño arquitectónico a un esqueleto en OpenXava"
author: "Sergio Masin, Martin Burga, Mateo Cisneros, Jesus Guaygua, Julian Torres y Edwin Saa"
date: "Quito, diciembre de 2026"
lang: es
---

# Introducción

ClinicaCitas es una aplicación web para que los pacientes agenden, reprogramen y cancelen citas médicas, y para que el personal de la clínica administre la agenda de los médicos. Esta primera fase de implementación tenía un objetivo concreto: comprobar que el diagrama de clases y el diagrama entidad–relación se traducen a un esqueleto funcional en OpenXava, con pantallas generadas automáticamente. No se programó lógica de negocio ni interfaz personalizada.

El entorno fue OpenXava 8.0.2 (versión estable actual), Java 25, Spring Boot 4.1.2, Hibernate 7.4 y una base de datos HSQLDB 2.7.4 embebida. La aplicación se ejecuta con `mvn spring-boot:run` y queda disponible en `http://localhost:8080/clinicacitas`. Los detalles están en `docs/entorno.md`, y el mapeo atributo por atributo en `docs/mapeo.md`.

# 1. Resumen de clases implementadas

Todas las clases están en el paquete `ec.clinica.clinicacitas.model`. Las entidades heredan la clave primaria de `org.openxava.model.Identifiable`: `@Id @Hidden @UUID32 @Column(length=32) String id`, un UUID aleatorio guardado como 32 caracteres hexadecimales. Se eligió `String` y no `java.util.UUID` porque es el patrón que trae el propio framework y el que usan sus editores. Además, el antiguo `@GenericGenerator(strategy="uuid")` está obsoleto en Hibernate 7.

## Enumeraciones

| Enumeración | Valores | Origen |
|---|---|---|
| `Rol` | PACIENTE, RECEPCIONISTA, MEDICO, ADMINISTRADOR | Propuesto por el equipo (por confirmar) |
| `EstadoUsuario` | ACTIVO, INACTIVO | Propuesto (por confirmar) |
| `EstadoMedico` | ACTIVO, INACTIVO | Propuesto (por confirmar) |
| `EstadoCita` | PROGRAMADA, ATENDIDA, NO_ASISTIDA, CANCELADA | SRS (CU-03, CU-05, CU-07) |

Todas se guardan con `@Enumerated(EnumType.STRING)`, para que los datos no dependan del orden de los valores.

## Entidades

| Entidad | Atributos | Relaciones | Restricciones |
|---|---|---|---|
| `Usuario` | correo, passwordHash, rol, estado, consentimientoFecha | 1 a N `Bitacora` (`@OneToMany(mappedBy="usuario")`) | correo único y obligatorio; passwordHash fuera del listado (`@Tab`) y enmascarado (`@Password`) |
| `Paciente` | nombres, apellidos, cedula, telefono | 0..1 `Usuario` (`@OneToOne`, columna única); 1 a N `Cita` | cédula única; nombres, apellidos y cédula obligatorios |
| `Medico` | nombres, estado | 0..1 `Usuario` (`@OneToOne`, columna única); N a 1 `Especialidad`; 1 a N `Horario`, `Bloqueo` y `Cita` | especialidad obligatoria |
| `Especialidad` | nombre, estado (boolean) | 1 a N `Medico` | nombre único y obligatorio |
| `Horario` | diaSemana (1 a 7), horaInicio, horaFin (`LocalTime`) | N a 1 `Medico` | `@Min(1) @Max(7)`; horas obligatorias |
| `Bloqueo` | inicio, fin (`LocalDateTime`), motivo | N a 1 `Medico` | inicio y fin obligatorios |
| `Cita` | fechaHora (`LocalDateTime`), estado | N a 1 `Paciente`, N a 1 `Medico`, N a 1 `Usuario` opcional (`creadaPorUsuario`) | paciente, médico, fecha y estado obligatorios |
| `Bitacora` | accion, fecha, detalle | N a 1 `Usuario` | usuario, acción y fecha obligatorios |

Recepcionista y Administrador **no son clases**: el SRS no les asigna atributos propios, así que solo existen como valores de `Rol`.

Se comprobó en la base de datos real (consultando `INFORMATION_SCHEMA` de HSQLDB) que se generaron las 8 tablas, las 5 restricciones `UNIQUE` (correo, cédula, nombre de especialidad y `usuario_id` en Paciente y en Medico) y las 9 claves foráneas del diseño.

# 2. Capturas

Las capturas se tomaron automáticamente con Selenium y Firefox sobre la aplicación en ejecución. Los datos de ejemplo se crearon por la interfaz generada, no con SQL. La tabla completa, con el requisito que verifica cada captura, está en `docs/capturas.md`.

## 2.1 Inicio

![Pantalla de inicio de la aplicación generada.](capturas/01_inicio.png)

## 2.2 Usuario

![Listado de Usuario. No aparece la columna passwordHash.](capturas/02_usuario_lista.png)

![Detalle de un usuario con rol RECEPCIONISTA: contraseña enmascarada y colección de registros de bitácora (relación 1 a N).](capturas/03_usuario_detalle.png)

## 2.3 Paciente

![Listado de Paciente. El segundo paciente no tiene usuario (relación 0..1).](capturas/04_paciente_lista.png)

![Detalle de un paciente: campos obligatorios, usuario vinculado y colección de citas.](capturas/05_paciente_detalle.png)

## 2.4 Medico

![Listado de Medico con su especialidad y su usuario.](capturas/06_medico_lista.png)

![Detalle de un médico: especialidad y usuario como referencias, y colecciones de horarios, bloqueos y citas.](capturas/07_medico_detalle.png)

## 2.5 Especialidad

![Listado de Especialidad. El boolean `estado` aparece como la palabra "Estado".](capturas/08_especialidad_lista.png)

![Detalle de una especialidad con la colección de médicos.](capturas/09_especialidad_detalle.png)

## 2.6 Horario

![Listado de Horario.](capturas/10_horario_lista.png)

![Detalle de un horario con editores de hora (`LocalTime`).](capturas/11_horario_detalle.png)

## 2.7 Bloqueo

![Listado de Bloqueo.](capturas/12_bloqueo_lista.png)

![Detalle de un bloqueo: inicio y fin con fecha y hora (discrepancia 1).](capturas/13_bloqueo_detalle.png)

## 2.8 Cita

![Listado de Cita.](capturas/14_cita_lista.png)

![Detalle de una cita con el campo opcional "Creada por usuario" (discrepancia 2).](capturas/15_cita_detalle.png)

## 2.9 Bitacora

![Listado de Bitacora.](capturas/16_bitacora_lista.png)

![Detalle de un registro de bitácora.](capturas/17_bitacora_detalle.png)

## 2.10 Relación en uso: crear una cita

![Nueva cita: lista desplegable de pacientes abierta.](capturas/18_cita_seleccion_paciente.png)

![Nueva cita: paciente elegido y lista desplegable de médicos abierta.](capturas/19_cita_seleccion_medico.png)

![Formulario completo antes de grabar.](capturas/20_cita_formulario_completo.png)

![Listado de citas después de grabar: aparece la cita del 18/12/2026.](capturas/21_cita_guardada.png)

## 2.11 Validaciones

![Usuario con correo repetido: el guardado falla, pero el mensaje es el nombre interno de la restricción.](capturas/22_usuario_correo_repetido.png)

![Usuario sin correo: el guardado falla con un mensaje claro y el campo marcado.](capturas/23_usuario_obligatorio_vacio.png)

![Cita sin paciente ni médico: el guardado falla con dos mensajes.](capturas/24_cita_sin_paciente_ni_medico.png)

# 3. Reflexión: sorpresas y errores de lógica

## 3.1 Discrepancias entre el diagrama de clases y el ER

1. **Bloqueo (inicio/fin).** El diagrama de clases usa `datetime` para `inicio` y `fin`; el ER usa `fecha_inicio` y `fecha_fin`. Se implementó `LocalDateTime` con los nombres del diagrama de clases (captura 13). Es una diferencia de nombres y de nivel de detalle que los dos diagramas deberían unificar. CU-06 ("fecha, horas y motivo") apoya la fecha con hora.
2. **Cita.creadaPorUsuario.** Está en el ER y no en el diagrama de clases. Se incluyó como relación opcional (captura 15). Tiene sentido porque el recepcionista agenda a nombre del paciente, pero los diagramas no deberían contradecirse.
3. **Roles Recepcionista y Administrador.** En el diseño son actores con permisos distintos, pero OpenXava solo genera un módulo por entidad. Al ser valores de `Rol`, no tienen pantallas propias, y **el framework no genera seguridad por rol**: el usuario de desarrollo `admin` ve y modifica todo. Además, las filas de `Usuario` son solo datos: no son cuentas con las que se pueda iniciar sesión en OpenXava, que tiene su propio sistema de usuarios.
4. **Índice parcial para la doble reserva.** "No puede haber dos citas activas del mismo médico en la misma fechaHora" necesita un índice único **parcial** (`WHERE estado <> 'CANCELADA'`), que no se puede expresar con anotaciones JPA ni OpenXava. Un `@UniqueConstraint(medico, fechaHora)` total sería **incorrecto**, porque impediría volver a usar un horario cuya cita se canceló, y CU-05 dice que cancelar libera el horario.

## 3.2 Sorpresas de la traducción a OpenXava

- **`@Required` no es `NOT NULL`.** OpenXava valida `@Required` en la aplicación (capturas 23 y 24), pero la columna queda como opcional en la base de datos. Solo las claves foráneas con `optional=false` y los tipos primitivos quedaron `NOT NULL`. Cualquier escritura que no pase por OpenXava (scripts, otra aplicación) podría dejar nulos.
- **Mensajes de unicidad.** La restricción `UNIQUE` sobre el correo funciona (no se insertó el duplicado), pero el usuario ve el nombre técnico de la restricción, `ukhhpke604cqf41i0e64hndw4cu` (captura 22), en lugar del mensaje "correo ya registrado" que pide CU-01.
- **Ocultar un campo no es protegerlo.** `passwordHash` no aparece en el listado y se ve enmascarado en el formulario, pero su valor se envía en el HTML de la página de detalle. Como esta fase no genera el hash, lo que viaja es la contraseña en claro. La regla del diseño se cumple a la vista, no en el contenido de la página.
- **Nombres de columnas.** Hibernate usa el nombre del atributo (`fechaHora` pasa a `FECHAHORA`), no el estilo con guion bajo del ER (`fecha_hora`).
- **Clave UUID.** El patrón clásico (`@GenericGenerator`) está obsoleto en Hibernate 7. OpenXava 8 ofrece su propia anotación `@UUID32`, que fue la que se usó.
- **Presentación.** Las listas desplegables de referencias muestran en mayúscula la letra que sigue a una vocal con tilde ("CardiologíA", "Ana MaríA"; capturas 18 a 20). Los datos se guardan bien. Es un defecto de presentación del framework.

## 3.3 Errores de lógica y huecos encontrados en el diseño

Al traducir el modelo aparecieron reglas del SRS que el modelo no puede soportar, o que se contradicen entre sí. No se inventaron atributos para cubrirlas: se dejan como preguntas para el equipo (P1 a P11 en `docs/mapeo.md`).

- **Bitácora sin usuario para las acciones del sistema.** `Bitacora.usuario` es obligatorio, pero el recordatorio automático (CU-08) y los intentos de inicio de sesión fallidos con un correo inexistente (RNF-07) no tienen un usuario autenticado. Hay que hacerlo opcional o definir un usuario "SISTEMA" (P9).
- **Bloqueo por intentos fallidos sin atributos.** El RF de autenticación exige bloquear 15 minutos tras 5 intentos fallidos, pero `Usuario` no tiene ni contador ni fecha de desbloqueo (P3).
- **Recordatorios duplicables.** Nada indica que el recordatorio de 24 horas ya se envió, así que el proceso podría reenviarlo (P10).
- **Consentimiento opcional vs. obligatorio.** `consentimientoFecha` es opcional en el modelo, pero CU-01 3a impide registrarse sin consentimiento. Es una regla condicional, solo para pacientes, que no se puede expresar con `@Required` (P2).
- **Coherencia temporal ausente.** No hay reglas para `horaInicio < horaFin`, para `inicio < fin` ni para evitar solapamientos de horarios. Hoy se puede guardar un bloqueo que termina antes de empezar (P8).
- **Criterios inconsistentes.** `Especialidad.estado` es `boolean` y `Medico.estado` es un enum. En el listado, el boolean se muestra como la palabra "Estado" (captura 08) (P6). `Medico` tiene `nombres` pero no `apellidos`, a diferencia de `Paciente` (P5). Y CU-01 no pide apellidos para el registro del paciente (P4).
- **`diaSemana` sin convención.** No está definido si 1 es lunes (ISO, igual que `java.time.DayOfWeek`) o domingo, y la interfaz solo muestra el número (P7).

# 4. Limitaciones

- **Índice parcial de doble reserva: no implementado.** En fases posteriores hará falta un script SQL (por ejemplo, en PostgreSQL: `CREATE UNIQUE INDEX cita_medico_fecha_activa ON cita (medico_id, fechahora) WHERE estado <> 'CANCELADA'`) o una validación en la capa de servicio con control de concurrencia, para cumplir RNF-08 (ninguna doble reserva en las pruebas de carga). HSQLDB, la base de datos de desarrollo, no admite índices parciales, así que esta regla también obliga a elegir la base de datos de producción.
- **Seguridad por rol: no implementada.** OpenXava (sin XavaPro) no genera permisos por rol ni vincula sus cuentas con la entidad `Usuario`. RNF-06 (un paciente no ve citas de otros pacientes) queda sin cubrir.
- **Contraseñas.** No se calcula el hash (BCrypt o Argon2) y el valor llega al navegador. No debe usarse con datos reales.
- **Sin lógica de negocio.** No se implementaron disponibilidad, reprogramación, la regla de las 2 horas para cancelar, los recordatorios ni la bitácora automática. Esta fase lo excluía.
- **Base de datos de desarrollo.** Es HSQLDB embebida con el usuario por defecto `admin/admin`. Solo sirve para el entorno local.
- **Diagramas originales.** Los archivos del diagrama de clases y del ER no estaban en la carpeta de trabajo. El mapeo se hizo a partir del resumen del modelo en `CLAUDE.md` y se contrastó con el SRS. Conviene que el equipo lo revise contra los diagramas.

# 5. Conclusiones

- El modelo de dominio **se traduce a OpenXava casi sin fricción**. Las 8 entidades y 4 enumeraciones generaron módulos de listado y detalle funcionales, con referencias elegibles desde listas, colecciones para las relaciones 1 a N y validaciones de campos obligatorios, sin escribir código de interfaz. El esquema generado reproduce las claves, las restricciones de unicidad y las claves foráneas del diseño.
- La traducción sirvió sobre todo como **revisión del diseño**. Las sorpresas no estuvieron en lo que el framework genera, sino en lo que el diseño no dice: reglas condicionales, coherencia temporal, acciones del sistema sin usuario, estados sin atributos de soporte y una regla de integridad (doble reserva) que no se puede expresar de forma declarativa.
- Las capas que el framework no genera (seguridad por rol, hash de contraseñas, mensajes de error de dominio y validaciones entre campos) son el trabajo principal de la siguiente fase, junto con la elección de una base de datos de producción que admita índices parciales.
- Antes de esa fase, el equipo debe resolver las preguntas P1 a P11 y unificar el diagrama de clases y el ER (discrepancias 1 y 2).
