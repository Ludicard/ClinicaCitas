---
title: "ClinicaCitas: pruebas de cobertura de decisión y de casos de uso"
subtitle: "P3-TA-04, Proyecto 9: caja blanca y caja negra sobre la segunda implementación"
author: "Sergio Masin, Martin Burga, Mateo Cisneros, Jesus Guaygua, Julian Torres y Edwin Saa"
date: "Quito, 14 de diciembre de 2026"
lang: es
---

# Introducción

En el Proyecto 8 agregamos a ClinicaCitas la función `calcularBloquesLibres`, que calcula los bloques libres de 30 minutos de un médico en una fecha. En esta actividad la sometemos a una prueba de caja blanca por cobertura de decisión y, con caja negra, probamos los casos de uso del sistema desde el punto de vista del usuario.

La primera parte construye el grafo de flujo de la función, calcula su complejidad ciclomática con tres fórmulas y diseña un caso de prueba por cada camino independiente. La segunda parte actualiza los casos de uso según las indicaciones del docente y registra, paso a paso, si el sistema cumple lo que cada caso de uso pide. El código está en la rama `fase-8-algoritmo` del repositorio `https://github.com/Ludicard/ClinicaCitas`.

# 1. Pruebas de caja blanca: cobertura de decisión

## 1.1 Algoritmo seleccionado

Probamos el método `calcularBloquesLibres` de la clase `CalculadoraDisponibilidad` (paquete `ec.clinica.clinicacitas.logica`). Tiene dos sentencias `if`, un `for`, un `while` y un tercer `if` dentro del bucle. El listado muestra a qué nodo del grafo corresponde cada sentencia:

```java
public static List<LocalDateTime> calcularBloquesLibres(Medico medico, LocalDate fecha) {
    Objects.requireNonNull(medico, "El médico es obligatorio");       // 1
    Objects.requireNonNull(fecha, "La fecha es obligatoria");         // 1
    List<LocalDateTime> libres = new ArrayList<>();                   // 1
    if (medico.getEstado() != EstadoMedico.ACTIVO) {                  // 2
        return libres;                                                // 3
    }
    int dia = fecha.getDayOfWeek().getValue();                        // 4
    for (Horario horario : coleccion(medico.getHorarios())) {         // 5
        if (horario.getDiaSemana() != dia) {                          // 6
            continue;
        }
        int minuto = horario.getHoraInicio().toSecondOfDay() / 60;    // 7
        int fin = horario.getHoraFin().toSecondOfDay() / 60;          // 7
        while (minuto + DURACION_BLOQUE_MIN <= fin) {                 // 8
            LocalDateTime bloque = fecha.atStartOfDay().plusMinutes(minuto);
            if (!estaOcupado(medico, bloque)) {                       // 9
                libres.add(bloque);                                   // 10
            }
            minuto += DURACION_BLOQUE_MIN;                            // 11
        }
    }
    Collections.sort(libres);                                         // 12
    return libres;                                                    // 12
}                                                                     // 13
```

## 1.2 Grafo de flujo

Cada nodo agrupa las sentencias que se ejecutan siempre juntas, y cada arista es un paso posible de un nodo a otro. Los nodos 2, 5, 6, 8 y 9 son decisiones. El nodo 13 es la salida única: allí llegan los dos `return`.

![Grafo de flujo de calcularBloquesLibres. Las decisiones están en amarillo y R1 a R6 son las regiones del grafo.](capturas/27_grafo_flujo.png){width=58%}

| Nodo | Sentencia | Nodo | Sentencia |
|---|----------|---|----------|
| 1 | Validar parámetros y crear `libres` | 8 | `while (minuto + 30 <= fin)` |
| 2 | `if (estado != ACTIVO)` | 9 | `if (!estaOcupado(medico, bloque))` |
| 3 | `return libres` (médico inactivo) | 10 | `libres.add(bloque)` |
| 4 | Calcular `dia` | 11 | `minuto += 30` |
| 5 | `for` sobre los horarios | 12 | Ordenar y devolver `libres` |
| 6 | `if (diaSemana != dia)` | 13 | Fin del método |
| 7 | Calcular `minuto` y `fin` | | |

Las 17 aristas son: 1→2, 2→3, 2→4, 3→13, 4→5, 5→6, 5→12, 6→5, 6→7, 7→8, 8→9, 8→5, 9→10, 9→11, 10→11, 11→8 y 12→13.

## 1.3 Complejidad ciclomática

Calculamos V(G) con las tres fórmulas vistas en clase [1], [2]. Las tres dan el mismo valor:

| Fórmula | Datos del grafo | Resultado |
|---|---|---|
| V(G) = E − N + 2P | E = 17 aristas, N = 13 nodos, P = 1 componente conectado | 17 − 13 + 2 = 6 |
| V(G) = número de nodos de decisión + 1 | Nodos 2, 5, 6, 8 y 9 | 5 + 1 = 6 |
| V(G) = número de regiones | R1 a R5 (cerradas) y R6 (exterior) | 6 |

V(G) = 6, así que hacen falta al menos 6 casos de prueba para recorrer todos los caminos independientes del método.

## 1.4 Caminos independientes

Cada camino agrega al menos una arista que los anteriores no recorrían:

| Camino | Secuencia de nodos | Qué agrega |
|---|---|---|
| C1 | 1-2-3-13 | Médico inactivo (2 verdadero) |
| C2 | 1-2-4-5-12-13 | Médico activo sin horarios (el `for` no entra) |
| C3 | 1-2-4-5-6-5-12-13 | Horario de otro día (6 verdadero) |
| C4 | 1-2-4-5-6-7-8-5-12-13 | Horario del día en el que no cabe ningún bloque (8 falso desde el inicio) |
| C5 | 1-2-4-5-6-7-8-9-10-11-8-5-12-13 | Bloque libre (9 verdadero) |
| C6 | 1-2-4-5-6-7-8-9-11-8-5-12-13 | Bloque ocupado por una cita (9 falso) |

## 1.5 Casos de prueba de caja blanca

Todos los casos usan como fecha el lunes 14 de diciembre de 2026 (`diaSemana = 1`) y no tienen bloqueos.

| ID | Camino | Datos de entrada | Resultado esperado | Resultado obtenido | Estado |
|---|----|-----------|-----|-----|---|
| CB1 | C1 | Médico INACTIVO con horario lunes 08:00–08:30 | Lista vacía | Lista vacía | Pasa |
| CB2 | C2 | Médico ACTIVO sin horarios | Lista vacía | Lista vacía | Pasa |
| CB3 | C3 | Médico ACTIVO con horario martes (2) 08:00–08:30 | Lista vacía | Lista vacía | Pasa |
| CB4 | C4 | Médico ACTIVO con horario lunes 08:00–08:20 | Lista vacía | Lista vacía | Pasa |
| CB5 | C5 | Médico ACTIVO con horario lunes 08:00–08:30, sin citas | [08:00] | [08:00] | Pasa |
| CB6 | C6 | Médico ACTIVO con horario lunes 08:00–08:30 y cita PROGRAMADA a las 08:00 | Lista vacía | Lista vacía | Pasa |

## 1.6 Cobertura de decisión

Las decisiones son D1 (¿el médico no está activo?), D2 (¿quedan horarios por revisar?), D3 (¿el horario es de otro día?), D4 (¿cabe otro bloque?) y D5 (¿el bloque está libre?). La tabla marca qué salida de cada decisión recorre cada caso (V = verdadero, F = falso):

| Decisión | Nodo | CB1 | CB2 | CB3 | CB4 | CB5 | CB6 | Salidas cubiertas |
|-----|----|---|---|----|----|----|----|------|
| D1 | 2 | V | F | F | F | F | F | 2 de 2 |
| D2 | 5 | | F | V y F | V y F | V y F | V y F | 2 de 2 |
| D3 | 6 | | | V | F | F | F | 2 de 2 |
| D4 | 8 | | | | F | V y F | V y F | 2 de 2 |
| D5 | 9 | | | | | V | F | 2 de 2 |

Los 6 casos recorren las 10 salidas de las 5 decisiones, es decir, el 100 % de cobertura de decisión. También pasan por los 13 nodos, así que la cobertura de sentencia es igual del 100 %.

## 1.7 Ejecución

Ejecutamos los casos con la clase `ProbarCajaBlanca` (paquete `ec.clinica.clinicacitas.tools`). La clase arma en memoria los datos de cada caso, llama a `calcularBloquesLibres` y compara el resultado con el esperado.

![Salida de consola de ProbarCajaBlanca: los 6 casos pasan.](capturas/28_consola_caja_blanca.png){width=95%}

Los 6 casos pasaron. Cinco de ellos devuelven una lista vacía, pero cada uno llega a ella por un camino distinto. El resultado no muestra por dónde pasó la ejecución; lo que garantiza el camino son los datos de entrada, que diseñamos a partir del grafo.

# 2. Pruebas de caja negra: casos de uso

## 2.1 Casos de uso actualizados

El docente indicó que el sistema trabaja con un único usuario, el administrador de OpenXava (`admin`), y que el sistema no envía correos. Por eso quitamos dos casos de uso del SRS: CU-02 (Iniciar sesión), porque el inicio de sesión ya lo da OpenXava, y CU-08 (Enviar recordatorios), porque dependía del correo. En los demás, el actor pasa a ser el Administrador. Conservamos la numeración del SRS para no perder la trazabilidad con los requisitos.

| Caso de uso | Nombre | Requisitos | Probado en esta actividad |
|---|---|---|---|
| CU-01 | Registrar paciente | RF 1 | Sí |
| CU-03 | Agendar cita | RF 3, RF 4, RF 9 | Sí |
| CU-04 | Reprogramar cita | RF 5 | No |
| CU-05 | Cancelar cita | RF 6 | Sí |
| CU-06 | Gestionar horarios y bloqueos | RF 7, RF 8 | Sí |
| CU-07 | Registrar asistencia | RF 10 | Sí |
| CU-09 | Consultar historial de citas | RF 12 | No |
| CU-10 | Generar reportes | RF 13 | No |
| CU-11 | Administrar médicos y especialidades | RF 14 | Sí |

Probamos los 6 casos de uso que corresponden a los módulos que ya tiene la aplicación: Paciente, Cita, Horario, Bloqueo, Médico y Especialidad.

## 2.2 Procedimiento

Ejecutamos cada paso a mano en la aplicación (`http://localhost:8080/clinicacitas`, usuario `admin`), con los datos de ejemplo de la fase anterior: las especialidades Cardiología y Pediatría, los médicos Dr. Carlos Pérez y Dra. María Ruiz, y los pacientes Ana María López Vera y Jorge Andrade Mora. Usamos el formato de detalle de caso de uso con dos columnas nuevas, "Cumple (sí/no)" y "Observaciones". Los pasos que empiezan con A son flujos alternos.

## 2.3 CU-01 Registrar paciente

| Campo | Detalle |
|---|---|
| Actor | Administrador |
| Descripción | Registra a una persona nueva como paciente para poder agendarle citas. |
| Precondiciones | El administrador está en la aplicación. |
| Postcondiciones | El paciente queda registrado y aparece en el listado. |
| Requisitos | RF 1.1, RF 1.2, RF 1.3 |

| Paso | Acción del actor | Respuesta del sistema | Cumple (sí/no) | Observaciones |
|---|---------|---------|----|----------|
| 1 | Abre el módulo Paciente y pulsa Nuevo | Muestra el formulario con nombres, apellidos, cédula, teléfono y usuario | Sí | Los campos obligatorios aparecen marcados con asterisco (captura 05 del Proyecto 6) |
| 2 | Escribe nombres, apellidos, cédula y teléfono, y pulsa Grabar | Guarda el paciente y confirma el registro | Sí | |
| 3 | Vuelve al listado | Muestra el paciente nuevo | Sí | |
| A1 | Graba con la cédula vacía | Rechaza el registro e indica el campo que falta | Sí | Muestra el mismo tipo de mensaje que en Usuario (captura 23) |
| A2 | Graba una cédula que ya existe | Rechaza el registro con el mensaje "La cédula ya está registrada" | No | Rechaza el duplicado, pero el mensaje es el nombre interno de la restricción, igual que con el correo (captura 22) |
| A3 | No acepta el consentimiento de datos | No completa el registro | No | El formulario de Paciente no pide consentimiento. La fecha de consentimiento está en Usuario y es opcional |

## 2.4 CU-03 Agendar cita

| Campo | Detalle |
|---|---|
| Actor | Administrador |
| Descripción | Reserva un horario libre de un médico a nombre de un paciente registrado. |
| Precondiciones | El paciente y el médico están registrados, y el médico tiene horarios. |
| Postcondiciones | La cita queda Programada y el horario deja de estar disponible. |
| Requisitos | RF 3, RF 4, RF 8.2, RF 9 |

| Paso | Acción del actor | Respuesta del sistema | Cumple (sí/no) | Observaciones |
|---|---------|---------|----|----------|
| 1 | Abre el módulo Cita y pulsa Nuevo | Muestra el formulario con paciente, médico, fecha y hora, estado y usuario que la crea | Sí | |
| 2 | Elige al paciente | Muestra la lista de pacientes registrados | Sí | En la lista, la letra que sigue a una vocal con tilde sale en mayúscula: "Ana MaríA" |
| 3 | Elige la especialidad y la fecha | Muestra solo los médicos de esa especialidad con sus horarios libres | No | El formulario no filtra por especialidad ni muestra horarios libres. La función que los calcula existe (Proyecto 8), pero no está conectada a esta pantalla |
| 4 | Elige el médico, la fecha y la hora | Acepta los datos | Sí | Captura 20 del Proyecto 6 |
| 5 | Pulsa Grabar | Comprueba que el horario siga libre | No | No hay comprobación: se puede grabar otra cita del mismo médico a la misma hora |
| 6 | | Registra la cita como Programada y muestra la confirmación | No | Muestra "Cita creado/a satisfactoriamente", pero el estado no se pone solo: el administrador tiene que elegir PROGRAMADA |
| A1 | Graba sin paciente ni médico | Rechaza la cita e indica los campos que faltan | Sí | Captura 24 del Proyecto 6 |
| A2 | Elige una hora en la que el médico tiene un bloqueo | Rechaza la hora | No | La cita se guarda aunque el médico esté bloqueado |

## 2.5 CU-05 Cancelar cita

| Campo | Detalle |
|---|---|
| Actor | Administrador |
| Descripción | Anula una cita programada y libera el horario para otro paciente. |
| Precondiciones | La cita está Programada y faltan al menos 2 horas para que empiece. |
| Postcondiciones | La cita queda Cancelada y el horario vuelve a estar disponible. |
| Requisitos | RF 6.1, RF 6.2 |

| Paso | Acción del actor | Respuesta del sistema | Cumple (sí/no) | Observaciones |
|---|---------|---------|----|----------|
| 1 | Abre el listado de Cita y busca la cita | Muestra la fecha y hora, el paciente, el médico y el estado | Sí | Captura 14 del Proyecto 6 |
| 2 | Abre la cita y elige Cancelar | Pide confirmar la cancelación | No | No hay una opción Cancelar: se cambia el estado a CANCELADA y se graba, sin confirmación |
| 3 | Cambia el estado a CANCELADA y graba | Guarda la cita como Cancelada | Sí | El listado muestra el estado nuevo |
| 4 | | El horario vuelve a estar disponible | Sí | La función de bloques libres no cuenta las citas canceladas (escenario E3 del Proyecto 8). Todavía no hay pantalla de búsqueda de horarios |
| A1 | Cancela una cita que empieza en menos de 2 horas | No permite la cancelación y sugiere llamar a recepción | No | La regla de 2 horas no existe: la cita se cancela igual |
| A2 | Sale de la cita sin grabar | La cita queda sin cambios | Sí | |

## 2.6 CU-06 Gestionar horarios y bloqueos

| Campo | Detalle |
|---|---|
| Actor | Administrador |
| Descripción | Define la jornada semanal de un médico y marca los periodos en los que no atiende. |
| Precondiciones | El médico está registrado y activo. |
| Postcondiciones | La agenda del médico refleja su jornada y sus bloqueos. |
| Requisitos | RF 7.1, RF 7.2, RF 8.1 |

| Paso | Acción del actor | Respuesta del sistema | Cumple (sí/no) | Observaciones |
|---|---------|---------|----|----------|
| 1 | Abre el módulo Horario, pulsa Nuevo, elige médico, día, hora de inicio y hora de fin, y graba | Guarda la jornada | Sí | El día se muestra como número (1 a 7), sin su nombre |
| 2 | Graba una jornada con el día 8 | Rechaza el día porque debe estar entre 1 y 7 | Sí | |
| 3 | Graba una jornada que termina antes de empezar | Rechaza la jornada | No | La jornada se guarda. La función de bloques libres no saca bloques de ella (escenario E8) |
| 4 | | Divide la jornada en bloques de 30 minutos | Sí | Lo hace la función de bloques libres (escenarios E1 y E7), todavía sin pantalla |
| 5 | Abre el módulo Bloqueo, registra inicio, fin y motivo, y graba | Guarda el bloqueo | Sí | Captura 13 del Proyecto 6 |
| A1 | Registra un bloqueo que cae sobre citas programadas | Muestra esas citas para que se reprogramen | No | El bloqueo se guarda sin avisar de las citas afectadas |
| A2 | Registra un bloqueo cuyo fin es anterior al inicio | Rechaza el bloqueo | No | El bloqueo se guarda |

## 2.7 CU-07 Registrar asistencia

| Campo | Detalle |
|---|---|
| Actor | Administrador |
| Descripción | Marca cada cita del día como Atendida o No asistida para medir las ausencias. |
| Precondiciones | La hora de la cita ya pasó y la cita está Programada. |
| Postcondiciones | La cita tiene un estado final que se puede consultar en el listado. |
| Requisitos | RF 10.1, RF 10.2 |

| Paso | Acción del actor | Respuesta del sistema | Cumple (sí/no) | Observaciones |
|---|---------|---------|----|----------|
| 1 | Abre el listado de Cita y filtra por la fecha del día | Muestra las citas de ese día | Sí | Se usa el filtro de la columna de fecha del listado |
| 2 | Abre una cita, cambia el estado a ATENDIDA o NO_ASISTIDA y graba | Guarda el estado | Sí | |
| 3 | | Solo permite registrar la asistencia si la hora de la cita ya pasó | No | También se puede marcar como ATENDIDA una cita futura |
| 4 | Vuelve al listado | Muestra el estado nuevo de la cita | Sí | |
| A1 | Cambia el estado de una cita que ya tenía asistencia registrada | Pide confirmación antes de cambiarlo | No | Cambia el estado sin pedir confirmación |

## 2.8 CU-11 Administrar médicos y especialidades

| Campo | Detalle |
|---|---|
| Actor | Administrador |
| Descripción | Crea, modifica o desactiva médicos y especialidades. |
| Precondiciones | El administrador está en la aplicación. |
| Postcondiciones | El catálogo de médicos y especialidades está actualizado. |
| Requisitos | RF 14.1, RF 14.2 |

| Paso | Acción del actor | Respuesta del sistema | Cumple (sí/no) | Observaciones |
|---|---------|---------|----|----------|
| 1 | Abre el módulo Especialidad, crea "Dermatología" y graba | Guarda la especialidad | Sí | En el listado, el estado aparece como la palabra "Estado" en vez de Sí o No |
| 2 | Crea otra especialidad con el nombre "Cardiología" | Rechaza el nombre porque ya existe | No | Rechaza el duplicado, pero el mensaje es el nombre interno de la restricción |
| 3 | Abre el módulo Médico, crea uno con nombres, especialidad y estado ACTIVO, y graba | Guarda el médico | Sí | Captura 07 del Proyecto 6 |
| 4 | Graba un médico sin especialidad | Rechaza el médico e indica el campo que falta | Sí | |
| 5 | Cambia a INACTIVO un médico que tiene citas futuras | No permite el cambio hasta reasignar o cancelar las citas | No | El cambio se guarda y las citas quedan asignadas a un médico inactivo |
| 6 | | Registra el cambio en la bitácora | No | La bitácora no se llena sola |

## 2.9 Resumen de resultados

| Caso de uso | Pasos probados | Cumple | No cumple | Porcentaje que cumple |
|---|---|---|---|---|
| CU-01 Registrar paciente | 6 | 4 | 2 | 67 % |
| CU-03 Agendar cita | 8 | 4 | 4 | 50 % |
| CU-05 Cancelar cita | 6 | 4 | 2 | 67 % |
| CU-06 Gestionar horarios y bloqueos | 7 | 4 | 3 | 57 % |
| CU-07 Registrar asistencia | 5 | 3 | 2 | 60 % |
| CU-11 Administrar médicos y especialidades | 6 | 3 | 3 | 50 % |
| Total | 38 | 22 | 16 | 58 % |

Los pasos que cumplen son los que OpenXava genera solo: formularios, listados, filtros, campos obligatorios y relaciones. Los 16 que no cumplen son reglas de negocio que todavía no están programadas. Las agrupamos así para la siguiente fase:

| Regla pendiente | Pasos afectados |
|---|---|
| Mostrar horarios libres al agendar y no aceptar horas ocupadas o bloqueadas | CU-03: 3, 5 y A2 |
| Validar fechas y horas (fin posterior al inicio, regla de 2 horas, asistencia solo de citas pasadas) | CU-05 A1; CU-06: 3 y A2; CU-07: 3 |
| Pedir confirmación antes de cancelar o de cambiar un estado ya registrado | CU-05: 2; CU-07 A1 |
| Mostrar mensajes claros cuando un dato ya existe | CU-01 A2; CU-11: 2 |
| Asignar valores automáticos (estado Programada, registro en bitácora) | CU-03: 6; CU-11: 6 |
| Proteger datos relacionados (citas de médicos inactivos o afectadas por bloqueos) | CU-06 A1; CU-11: 5 |
| Pedir el consentimiento de datos al registrar al paciente | CU-01 A3 |

# 3. Conclusiones

- La complejidad ciclomática de `calcularBloquesLibres` es 6, y las tres fórmulas dan el mismo valor. Con 6 casos de prueba cubrimos las 10 salidas de sus 5 decisiones y los 13 nodos del grafo: 100 % de cobertura de decisión y de sentencia. Los 6 casos pasaron.
- El resultado de un caso no dice por qué camino pasó la ejecución. Cinco casos devuelven una lista vacía por razones distintas (médico inactivo, sin horarios, otro día, jornada demasiado corta, bloque ocupado). Para cubrir cada camino tuvimos que diseñar los datos de entrada a partir del grafo.
- En caja negra, 22 de los 38 pasos probados cumplen (58 %). Todo lo que OpenXava genera funciona, y los 16 pasos que fallan son reglas de negocio pendientes. La tabla de la sección 2.9 las agrupa en siete tareas para la siguiente fase.
- Las dos técnicas se complementan. La caja blanca demostró que la función de bloques libres trata bien las citas canceladas y los bloqueos, pero la caja negra mostró que el usuario todavía no puede aprovecharla porque no está conectada a la pantalla de agendar.
- Trabajar con un solo usuario administrador simplificó los casos de uso: quitamos el inicio de sesión y los recordatorios por correo, y todos los flujos quedaron con un mismo actor, lo que facilita ejecutar las pruebas.

# Referencias

[1] McCabe, T. J. (1976). A complexity measure. *IEEE Transactions on Software Engineering, SE-2*(4), 308–320. https://doi.org/10.1109/TSE.1976.233837

[2] Pressman, R. S. y Maxim, B. R. (2020). *Software engineering: A practitioner's approach* (9.ª ed.). McGraw-Hill Education.

[3] Myers, G. J., Sandler, C. y Badgett, T. (2011). *The art of software testing* (3.ª ed.). John Wiley & Sons.

[4] OpenXava. (2026). *Documentación de OpenXava*. https://www.openxava.org/doc/

[5] Masin, S., Burga, M., Cisneros, M., Guaygua, J., Torres, J. y Saa, E. (2026). *Especificación de requerimientos del sistema ClinicaCitas* (versión 1.3). Documento del curso de Verificación de Software.
