# CLAUDE.md: Proyecto ClinicaCitas (OpenXava, P3-TA1 Proyecto 6)

## Contexto académico

Proyecto grupal del curso de Análisis de Sistemas (IT management). Equipo de 6 integrantes: Sergio Masin, Martin Burga, Mateo Cisneros, Jesus Guaygua, Julian Torres y Edwin Saa. Ciudad del caso: Quito.

El sistema es ClinicaCitas: una aplicación web para que pacientes agenden, reprogramen y cancelen citas médicas, y para que el personal de la clínica administre la agenda de los médicos.

Esta tarea es la primera fase de implementación. Su objetivo es verificar que el diseño arquitectónico (diagrama de clases y diagrama entidad–relación) se traduce a un esqueleto funcional en OpenXava, con pantallas generadas automáticamente. No es la implementación completa: no se programa lógica de negocio compleja ni la interfaz personalizada.

## Documentos de referencia

- Diagrama de clases (UML): modelo de dominio.
- Diagrama entidad–relación (ER): esquema relacional con PK y FK.
- SRS: especificación de requisitos (casos de uso, RF y RNF).
- Documento de arquitectura: secciones 6 (vistas C4) y 7 (diseño de clases y base de datos).

Si hay diferencias entre el diagrama de clases y el ER, implementar lo indicado en la sección "Discrepancias conocidas" y dejarlo documentado en el informe.

## Modelo de dominio

### Enumeraciones
- Rol: PACIENTE, RECEPCIONISTA, MEDICO, ADMINISTRADOR. (Valores propuestos: confirmar con el equipo.)
- EstadoUsuario: ACTIVO, INACTIVO. (Propuesto: confirmar.)
- EstadoMedico: ACTIVO, INACTIVO. (Propuesto: confirmar.)
- EstadoCita: PROGRAMADA, ATENDIDA, NO_ASISTIDA, CANCELADA. (Definido en el SRS.)

### Entidades

Usuario
- id: UUID (clave primaria)
- correo: String, único, obligatorio
- passwordHash: String, obligatorio, NO visible en listados ni formularios de consulta
- rol: Rol, obligatorio
- estado: EstadoUsuario, obligatorio
- consentimientoFecha: LocalDateTime (LOPDP)
- Relaciones: 1 a 0..1 con Paciente, 1 a 0..1 con Medico, 1 a N con Bitacora.

Paciente
- id: UUID
- nombres: String, obligatorio
- apellidos: String, obligatorio
- cedula: String, único, obligatorio
- telefono: String
- usuario: Usuario, 0..1, único (un usuario tiene como máximo un perfil de paciente)
- Relaciones: 1 a N con Cita.

Medico (en el diagrama aparece como "Medico", sin acento, para la clase Java)
- id: UUID
- nombres: String, obligatorio
- estado: EstadoMedico, obligatorio
- usuario: Usuario, 0..1, único
- especialidad: Especialidad, N a 1, obligatorio
- Relaciones: 1 a N con Horario, 1 a N con Bloqueo, 1 a N con Cita.

Especialidad
- id: UUID
- nombre: String, único, obligatorio
- estado: boolean
- Relaciones: 1 a N con Medico.

Horario
- id: UUID
- medico: Medico, N a 1, obligatorio
- diaSemana: int (1 a 7)
- horaInicio: LocalTime, obligatorio
- horaFin: LocalTime, obligatorio

Bloqueo
- id: UUID
- medico: Medico, N a 1, obligatorio
- inicio: LocalDateTime, obligatorio (ver discrepancia 1)
- fin: LocalDateTime, obligatorio (ver discrepancia 1)
- motivo: String

Cita
- id: UUID
- paciente: Paciente, N a 1, obligatorio
- medico: Medico, N a 1, obligatorio
- fechaHora: LocalDateTime, obligatorio
- estado: EstadoCita, obligatorio
- creadaPorUsuario: Usuario, opcional (ver discrepancia 2)

Bitacora
- id: UUID
- usuario: Usuario, N a 1, obligatorio
- accion: String, obligatorio
- fecha: LocalDateTime, obligatorio
- detalle: String

Recepcionista y Administrador NO son clases. Son valores del campo rol de Usuario, porque el SRS no les asigna atributos propios. No crear entidades para ellos.

## Reglas de integridad
- correo, cedula y nombre de Especialidad son únicos.
- Un usuario tiene como máximo un perfil de paciente y como máximo un perfil de médico.
- No deben existir dos citas activas para el mismo médico y la misma fechaHora. En esta fase NO se implementa con índice parcial en JPA. Documentar en el informe que requiere un script SQL o validación de servicio en fases posteriores.

## Discrepancias conocidas (documentar en el informe)
1. Bloqueo: el diagrama de clases usa datetime para inicio y fin; el ER usa fecha_inicio y fecha_fin. Decisión en esta fase: LocalDateTime para ambos. Registrarlo como hallazgo.
2. Cita.creadaPorUsuario aparece en el ER y no en el diagrama de clases. Decisión: incluirlo en la entidad y registrar la diferencia.
3. Roles Recepcionista y Administrador: no tienen pantallas propias en OpenXava; la seguridad por rol no la genera el framework. Registrarlo como sorpresa de la traducción.
4. Índice único parcial de la regla de doble reserva: no expresable con anotaciones. Registrarlo como limitación.

## Reglas de trabajo para Claude Code
- Trabajar en esta carpeta. No modificar los documentos de referencia.
- Antes de crear cada entidad, confirmar en el diagrama sus atributos y tipos.
- Usar UUID como clave primaria (String con generador UUID o java.util.UUID, según lo que soporte la versión de OpenXava instalada). Documentar la elección.
- Mantener nombres de clases y atributos en español tal como aparecen en el diagrama, salvo que Java o OpenXava lo impidan; en ese caso, documentarlo.
- No inventar atributos ni relaciones que no estén en los diagramas. Si falta algo, anotarlo en el informe como pregunta.
- Capturas: guardar todas en la carpeta capturas/ con nombre numerado y descriptivo (01_inicio.png, 02_lista_usuario.png, etc.).
- Cada captura debe corresponder a una pantalla que el informe menciona.
- Commits pequeños con mensajes en español.
- No subir credenciales ni archivos de configuración sensibles al repositorio.

## Entregables
1. Código fuente de la aplicación OpenXava en el repositorio (carpeta raíz de este proyecto).
2. Carpeta capturas/ con las pantallas generadas automáticamente: inicio, listado y detalle de cada entidad, y al menos una pantalla que muestre una relación (por ejemplo, en Cita, seleccionar un paciente y un médico desde la lista).
3. Informe de avance (INFORME.md, luego PDF o Word) con: resumen de clases implementadas, capturas, reflexión sobre sorpresas y errores de lógica encontrados en el diseño, y las discrepancias conocidas de esta sección.
4. Enlace al repositorio de GitHub.
