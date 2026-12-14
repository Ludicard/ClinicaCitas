---
title: "ClinicaCitas: informe de la segunda fase de implementación"
subtitle: "P3-TA-03, Proyecto 8: algoritmo de bloques libres en OpenXava"
author: "Sergio Masin, Martin Burga, Mateo Cisneros, Jesus Guaygua, Julian Torres y Edwin Saa"
date: "Quito, 14 de diciembre de 2026"
lang: es
---

# Introducción

En la fase anterior (Proyecto 6) comprobamos que el diagrama de clases y el diagrama entidad–relación de ClinicaCitas se traducen a un esqueleto funcional en OpenXava, con pantallas generadas por el framework y sin lógica de negocio. En esta segunda fase agregamos la primera función con lógica propia. El objetivo es tener un algoritmo con decisiones y bucles cuya estructura interna se pueda verificar con pruebas de caja blanca en la siguiente actividad.

La función elegida calcula los bloques libres de 30 minutos de un médico en una fecha. El entorno es el mismo de la fase anterior: OpenXava 8.0.2, Spring Boot 4.1.2, Hibernate 7.4 y HSQLDB 2.7.4 embebida, con nivel de lenguaje Java 17 [1]. El código está en la rama `fase-8-algoritmo` del repositorio `https://github.com/Ludicard/ClinicaCitas`.

# 1. Elección de la función

Elegimos el cálculo de bloques libres porque es el centro de la agenda. Sin él, el sistema no puede mostrar horarios para agendar (CU-03) ni evitar que se reserve una hora ocupada. La función atiende tres requisitos del SRS [2]:

| Requisito | Qué pide | Cómo lo atiende la función |
|---|---|---|
| RF 7.2 | Dividir la jornada en bloques de 30 minutos | Recorre cada jornada del día en pasos de 30 minutos |
| RF 3.2 | Mostrar solo los horarios libres de cada médico | Descarta los bloques que se cruzan con una cita activa |
| RF 8.2 | No aceptar citas en horarios bloqueados | Descarta los bloques que se cruzan con un bloqueo |

Además, la función usa las relaciones que ya existen en el modelo: `Medico` con sus colecciones de `Horario`, `Bloqueo` y `Cita`. No agregamos atributos ni entidades nuevas.

# 2. Diseño del algoritmo

## 2.1 Entradas, salida y reglas

- **Entradas:** un médico (`Medico`) y una fecha (`LocalDate`).
- **Salida:** la lista ordenada con la hora de inicio de cada bloque libre (`List<LocalDateTime>`). Si no hay bloques libres, la lista está vacía.

Las reglas son cinco:

1. Si el médico no está `ACTIVO`, no tiene bloques libres.
2. Solo cuentan los horarios cuyo `diaSemana` coincide con el día de la fecha. Usamos la convención ISO de `java.time.DayOfWeek`: 1 es lunes y 7 es domingo [3]. Así respondemos la pregunta P7 que quedó abierta en la fase anterior.
3. Un bloque entra solo si cabe completo antes de `horaFin`. Una jornada de 08:00 a 09:45 da tres bloques y no cuatro.
4. Un bloque está ocupado si se cruza con un bloqueo o con una cita que no esté `CANCELADA`. Una cita cancelada libera su horario, como pide CU-05.
5. Los intervalos son semiabiertos, de la forma [inicio, fin). Un bloque que termina a las 10:00 no choca con un bloqueo que empieza a las 10:00.

## 2.2 Pseudocódigo

```text
FUNCIÓN calcularBloquesLibres(medico, fecha)
    libres ← lista vacía
    SI medico.estado ≠ ACTIVO ENTONCES
        DEVOLVER libres
    FIN SI
    dia ← día de la semana de fecha (1 = lunes ... 7 = domingo)
    PARA CADA horario EN medico.horarios HACER
        SI horario.diaSemana ≠ dia ENTONCES
            CONTINUAR con el siguiente horario
        FIN SI
        minuto ← horario.horaInicio expresada en minutos
        fin    ← horario.horaFin expresada en minutos
        MIENTRAS minuto + 30 ≤ fin HACER
            bloque ← fecha a las (minuto / 60):(minuto mod 60)
            SI NO estaOcupado(medico, bloque) ENTONCES
                agregar bloque a libres
            FIN SI
            minuto ← minuto + 30
        FIN MIENTRAS
    FIN PARA
    ordenar libres
    DEVOLVER libres
FIN FUNCIÓN

// El bloque ocupa el intervalo [bloque, bloque + 30)
FUNCIÓN estaOcupado(medico, bloque)
    PARA CADA bloqueo EN medico.bloqueos HACER
        SI el bloque se cruza con [bloqueo.inicio, bloqueo.fin) ENTONCES
            DEVOLVER verdadero
    PARA CADA cita EN medico.citas HACER
        SI cita.estado ≠ CANCELADA
           Y el bloque se cruza con [cita.fechaHora, cita.fechaHora + 30) ENTONCES
            DEVOLVER verdadero
    DEVOLVER falso
FIN FUNCIÓN
```

## 2.3 Diagrama de flujo

![Diagrama de flujo de calcularBloquesLibres. Los rombos son las cinco decisiones del algoritmo.](capturas/25_flujo_bloques_libres.png){width=62%}

# 3. Implementación en OpenXava

## 3.1 Ubicación en el código

Creamos el paquete `ec.clinica.clinicacitas.logica` con la clase de utilidad `CalculadoraDisponibilidad`. La separamos de las entidades porque la regla usa tres colecciones de `Medico` a la vez y no pertenece a una sola entidad. Este paquete se suma a `model` y a `tools` en el diagrama de componentes del documento final.

| Archivo | Contenido |
|---|---|
| `src/main/java/ec/clinica/clinicacitas/logica/CalculadoraDisponibilidad.java` | El algoritmo: `calcularBloquesLibres` y su función auxiliar `estaOcupado` |
| `src/main/java/ec/clinica/clinicacitas/tools/ProbarBloquesLibres.java` | Programa que ejecuta la función con 11 escenarios y compara el resultado obtenido con el esperado |
| `docs/diagramas/flujo_bloques_libres.dot` | Fuente del diagrama de flujo (Graphviz) |

## 3.2 Código de la función principal

```java
public static List<LocalDateTime> calcularBloquesLibres(Medico medico, LocalDate fecha) {
    Objects.requireNonNull(medico, "El médico es obligatorio");
    Objects.requireNonNull(fecha, "La fecha es obligatoria");

    List<LocalDateTime> libres = new ArrayList<>();
    if (medico.getEstado() != EstadoMedico.ACTIVO) {
        return libres;
    }

    int dia = fecha.getDayOfWeek().getValue();
    for (Horario horario : coleccion(medico.getHorarios())) {
        if (horario.getDiaSemana() != dia) {
            continue;
        }
        int minuto = horario.getHoraInicio().toSecondOfDay() / 60;
        int fin = horario.getHoraFin().toSecondOfDay() / 60;
        while (minuto + DURACION_BLOQUE_MIN <= fin) {
            LocalDateTime bloque = fecha.atStartOfDay().plusMinutes(minuto);
            if (!estaOcupado(medico, bloque)) {
                libres.add(bloque);
            }
            minuto += DURACION_BLOQUE_MIN;
        }
    }
    Collections.sort(libres);
    return libres;
}
```

## 3.3 Decisiones de implementación

- **Minutos en vez de `LocalTime`.** `LocalTime.plusMinutes` da la vuelta a la medianoche: 23:45 más 30 minutos da 00:15. Con una jornada que termina a las 23:59, el bucle no terminaría nunca. Por eso el bucle trabaja con los minutos del día como números enteros. El escenario E11 lo comprueba.
- **Colecciones vacías.** En una entidad recién creada, las colecciones pueden ser `null`. La función auxiliar `coleccion` las trata como listas vacías para no lanzar `NullPointerException`.
- **Cruce de intervalos y no igualdad.** Una cita a las 08:15 ocupa parte de los bloques de 08:00 y de 08:30. Comparar solo la hora exacta habría dejado libres esos dos bloques. El escenario E10 lo comprueba.
- **Orden del resultado.** Un médico puede tener dos jornadas el mismo día, guardadas en cualquier orden. La lista se ordena al final para que la pantalla de agenda la muestre de forma cronológica (escenario E9).
- **Integración con OpenXava.** La función recibe la entidad `Medico` tal como la carga OpenXava. Para usarla en una pantalla basta llamarla desde una acción o una propiedad calculada, dentro de la sesión de persistencia, porque las colecciones del médico se cargan de forma diferida (`FetchType.LAZY`).

# 4. Verificación de la ejecución

Como la función todavía no tiene pantalla, la ejecutamos con la clase `ProbarBloquesLibres`. Esta clase crea médicos, horarios, bloqueos y citas en memoria con los mismos setters que usa OpenXava, llama a `calcularBloquesLibres` y compara el resultado con el esperado. No necesita la base de datos. Se ejecuta desde el IDE como aplicación Java, igual que `DBManager`. Todos los escenarios usan como fecha el lunes 14 de diciembre de 2026.

| ID | Escenario | Tipo | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|
| E1 | Jornada de 08:00 a 10:00 sin citas | Normal | 08:00, 08:30, 09:00, 09:30 | Igual al esperado |
| E2 | Cita programada a las 08:30 | Normal | 08:00, 09:00, 09:30 | Igual al esperado |
| E3 | Cita cancelada a las 08:30 | Regla de negocio | 08:00, 08:30, 09:00, 09:30 | Igual al esperado |
| E4 | Bloqueo de 09:00 a 10:00 | Normal | 08:00, 08:30 | Igual al esperado |
| E5 | Médico inactivo | Regla de negocio | Ninguno | Igual al esperado |
| E6 | Martes, con jornada solo los lunes | Límite | Ninguno | Igual al esperado |
| E7 | Jornada de 08:00 a 09:45 | Límite | 08:00, 08:30, 09:00 | Igual al esperado |
| E8 | Horario con inicio después del fin | Dato inválido | Ninguno | Igual al esperado |
| E9 | Dos jornadas el mismo día, en desorden | Límite | 08:00, 08:30, 14:00, 14:30 | Igual al esperado |
| E10 | Cita fuera de la grilla, a las 08:15 | Límite | 09:00, 09:30 | Igual al esperado |
| E11 | Jornada de 23:00 a 23:59 | Límite | 23:00 | Igual al esperado |

![Salida de consola de ProbarBloquesLibres: los 11 escenarios dan el resultado esperado.](capturas/26_consola_bloques_libres.png){width=100%}

Los 11 escenarios dieron el resultado esperado. La salida confirma que la función se activa y responde a cada regla: el estado del médico (E5), el día de la semana (E6), el límite del bucle (E7, E8 y E11), las citas activas y canceladas (E2, E3 y E10) y los bloqueos (E4).

# 5. Preparación para las pruebas de caja blanca

La siguiente actividad pide pruebas de caja blanca sobre esta función. Dejamos identificados sus puntos de decisión, que son la base del grafo de flujo, de la complejidad ciclomática [4] y de los casos de cobertura de sentencia y de decisión [5]:

| Decisión | Condición | Escenarios que la recorren por cada lado |
|---|---|---|
| D1 | ¿El médico no está activo? | Verdadero: E5. Falso: E1 |
| D2 | ¿Quedan horarios por revisar? (`for`) | Entra: E1. No quedan horarios: todos al terminar |
| D3 | ¿El horario es de otro día? | Verdadero: E6. Falso: E1 |
| D4 | ¿Cabe otro bloque? (`while`) | Entra: E1. No entra nunca: E8 |
| D5 | ¿El bloque está libre? | Verdadero: E1. Falso: E2 y E4 |

Con estos escenarios ya se recorren las dos salidas de cada decisión. En la próxima actividad los convertiremos en casos de prueba formales, con el grafo y el cálculo de la complejidad ciclomática con las tres fórmulas.

# 6. Limitaciones

- **Sin pantalla.** La función no está conectada a una vista de OpenXava. La actividad lo permite, pero la búsqueda de horarios (CU-03) necesitará una acción o una propiedad calculada que la llame.
- **Jornadas que se solapan.** Si un médico tiene dos jornadas del mismo día que se cruzan, por ejemplo de 08:00 a 10:00 y de 09:00 a 11:00, los bloques comunes aparecen dos veces (lo comprobamos: 09:00 y 09:30 salen repetidos). El modelo no impide guardar jornadas solapadas (pregunta P8 de la fase anterior). Hay que validarlo al guardar el horario o quitar los duplicados en la función.
- **Bloques ya pasados.** Si la fecha es hoy, la función también devuelve los bloques cuya hora ya pasó. La regla de 2 horas de anticipación (RF 5.1 y RF 6.1) se aplicará en la función de agendar.
- **Doble reserva concurrente.** La función informa qué bloques están libres, pero no impide que dos usuarios reserven el mismo bloque al mismo tiempo. Eso sigue necesitando el índice parcial o la validación con control de concurrencia que documentamos en la fase anterior (RNF 9).

# 7. Conclusiones

- La función cumple el objetivo de la práctica. Los 11 escenarios de la sección 4 dieron el resultado esperado, incluidos 6 casos límite o de datos inválidos, y la función usa las relaciones de `Medico` que ya existían, sin cambiar el modelo.
- Diseñar el algoritmo antes de programarlo obligó a cerrar una pregunta abierta del diseño. El SRS no decía qué día es el 1 en `diaSemana`. Elegimos la norma ISO (1 = lunes), que es la misma que usa Java, para no tener que convertir valores en el código.
- Pensar los casos límite reveló un error que el camino feliz no muestra. Si el bucle avanzara con `LocalTime`, una jornada que termina cerca de la medianoche no terminaría nunca, porque la hora vuelve a las 00:00. Trabajar con minutos enteros lo evitó, y el escenario E11 lo comprueba. Esto confirma que las pruebas deben incluir límites y no solo el caso normal.
- Comparar intervalos en lugar de horas exactas cambió el resultado en un caso real. Con una cita a las 08:15, la comparación por igualdad habría ofrecido dos bloques que en realidad están ocupados (E10).
- La función tiene cinco decisiones bien separadas y cada una ya tiene escenarios para sus dos salidas. Eso deja lista la base para la siguiente actividad: el grafo de flujo, la complejidad ciclomática y los casos de cobertura de sentencia y de decisión.

# Referencias

[1] OpenXava. (2026). *Documentación de OpenXava*. https://www.openxava.org/doc/

[2] Masin, S., Burga, M., Cisneros, M., Guaygua, J., Torres, J. y Saa, E. (2026). *Especificación de requerimientos del sistema ClinicaCitas* (versión 1.3). Documento del curso de Verificación de Software.

[3] Oracle. (2023). *Enum DayOfWeek* (Java SE 21 API). https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/DayOfWeek.html

[4] McCabe, T. J. (1976). A complexity measure. *IEEE Transactions on Software Engineering, SE-2*(4), 308–320. https://doi.org/10.1109/TSE.1976.233837

[5] Myers, G. J., Sandler, C. y Badgett, T. (2011). *The art of software testing* (3.ª ed.). John Wiley & Sons.
