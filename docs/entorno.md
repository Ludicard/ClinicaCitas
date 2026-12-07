# Entorno de desarrollo y ejecución

## Versiones

| Componente | Versión | Cómo se verificó |
|---|---|---|
| Java (JDK) | OpenJDK 25.0.5.1 (Red Hat) | `java -version` |
| Maven | 3.9.11 | `mvn -version` |
| OpenXava | **8.0.2** (versión estable actual) | Guía oficial "Getting started" y `maven-metadata.xml` de Maven Central (latest = release = 8.0.2) |
| Plataforma | Jakarta EE 11 (JPA 3.2, Bean Validation 3.1) | `AGENTS.md` y `persistence.xml` generados por el archetype |
| Spring Boot | 4.1.2 | Registro de arranque |
| Servidor web | Apache Tomcat 11.0.27, embebido | Registro de arranque |
| ORM | Hibernate ORM 7.4.13.Final | Registro de arranque |
| Base de datos | **HSQLDB 2.7.4**, servidor embebido en el puerto 1666, archivos en `data/clinicacitas-db.*` | Registro de arranque (`DBServer.start("clinicacitas-db")`) |
| Sistema operativo | Fedora Linux (kernel 7.3.6), x86_64 | |

El `pom.xml` compila con nivel de lenguaje Java 17 (`maven.compiler.source/target = 17`). Según el propio archetype, OpenXava 8 funciona con Java 17, 21 y 25.

## Creación del proyecto

Se siguió el método de la guía oficial (archetype de Maven `openxava-archetype`), con la versión fija y sin usar `RELEASE`:

```bash
mvn archetype:generate \
  -DarchetypeGroupId=org.openxava \
  -DarchetypeArtifactId=openxava-archetype \
  -DarchetypeVersion=8.0.2 \
  -DgroupId=ec.clinica \
  -DartifactId=clinicacitas \
  -Dversion=1.0 \
  -DinteractiveMode=false
```

Paquete base: `ec.clinica.clinicacitas`. Entidades en `ec.clinica.clinicacitas.model`.

El quickstart de la web usa otro archetype (`openxava-master-detail-archetype`), que trae entidades de ejemplo. Se eligió `openxava-archetype` para no mezclar clases ajenas al diseño.

## Ejecución

```bash
# Desde la raíz del proyecto
mvn spring-boot:run
```

- URL: **http://localhost:8080/clinicacitas**
- Usuario de desarrollo: `admin` / contraseña `admin`. Es el usuario por defecto que trae OpenXava en `src/main/resources/naviox-users.properties` y la propia pantalla de inicio lo muestra. **Solo sirve para el entorno local de desarrollo** y debe cambiarse antes de cualquier despliegue real.
- La clase `ClinicacitasApplication` arranca primero el servidor HSQLDB y luego Spring Boot. El esquema de tablas se crea y actualiza automáticamente (`jakarta.persistence.schema-generation.database.action = update`).
- Para empaquetar: `mvn package` genera `target/clinicacitas.war`.

## Notas

- `data/` (la base de datos local) y `target/` están en `.gitignore`.
- Para cambiar a PostgreSQL o MySQL: descomentar el driver en `pom.xml`, ajustar `application.properties` y comentar la línea `DBServer.start(...)` de `ClinicacitasApplication`.
- Las capturas se tomaron con Selenium 4 y Firefox 161 en modo headless (ver `herramientas/capturador/` y `docs/capturas.md`). Al principio de la Fase 2 se usó `firefox --headless --screenshot`, pero la captura 01 se volvió a tomar con Selenium para que la interfaz salga en español.
