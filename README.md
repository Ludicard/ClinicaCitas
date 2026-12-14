# ClinicaCitas

Esqueleto en OpenXava 8.0.2 del sistema ClinicaCitas (agenda de citas médicas, Quito). Primera fase de implementación del proyecto P3-TA1 (Proyecto 6): traducción del diagrama de clases y del diagrama entidad–relación a entidades JPA con pantallas generadas automáticamente.

Equipo: Sergio Masin, Martin Burga, Mateo Cisneros, Jesus Guaygua, Julian Torres y Edwin Saa.

## Ejecutar

Requisitos: Java 17 o superior (probado con Java 25) y Maven 3.9.

```bash
mvn spring-boot:run
```

Abrir http://localhost:8080/clinicacitas e iniciar sesión con el usuario de desarrollo `admin` / `admin`.

## Contenido

| Ruta | Contenido |
|---|---|
| `src/main/java/ec/clinica/clinicacitas/model/` | Entidades (Usuario, Paciente, Medico, Especialidad, Horario, Bloqueo, Cita, Bitacora) y enumeraciones |
| `INFORME.md`, `INFORME.docx`, `INFORME.pdf` | Informe de avance (Proyecto 6) |
| `INFORME_P8.md`, `INFORME_P8.docx`, `INFORME_P8.pdf` | Informe del algoritmo de bloques libres (Proyecto 8) |
| `INFORME_P9.md`, `INFORME_P9.docx`, `INFORME_P9.pdf` | Pruebas de cobertura de decisión y de casos de uso (Proyecto 9) |
| `src/main/java/ec/clinica/clinicacitas/logica/` | Lógica de negocio: `CalculadoraDisponibilidad` (bloques libres de 30 minutos) |
| `src/main/java/ec/clinica/clinicacitas/tools/ProbarBloquesLibres.java` | Programa que ejecuta el algoritmo con 11 escenarios |
| `src/main/java/ec/clinica/clinicacitas/tools/ProbarCajaBlanca.java` | Casos de caja blanca CB1 a CB6 (cobertura de decisión) |
| `capturas/` | Pantallas generadas por OpenXava (01 a 24), diagrama de flujo (25), salida de consola del algoritmo (26), grafo de flujo (27) y salida de consola de caja blanca (28) |
| `docs/mapeo.md` | Mapeo del diseño a OpenXava, discrepancias y preguntas abiertas |
| `docs/capturas.md` | Qué muestra cada captura y qué requisito verifica |
| `docs/entorno.md` | Versiones, base de datos y comandos |
| `herramientas/capturador/` | Programa Selenium que generó las capturas |
