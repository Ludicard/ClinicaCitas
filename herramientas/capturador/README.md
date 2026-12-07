# Capturador de pantallas (Fase 4)

Programa auxiliar, independiente de la aplicación, que usa Selenium y Firefox en modo headless para crear los datos de ejemplo por la interfaz de OpenXava y tomar las capturas de `capturas/`.

Requisitos: la aplicación en ejecución (`mvn spring-boot:run` en la raíz) y Firefox instalado. Selenium Manager descarga `geckodriver` automáticamente.

```bash
cd herramientas/capturador
# 1) Crear los datos de ejemplo (solo una vez, sobre una base de datos vacía)
mvn -q compile exec:java -Dexec.mainClass=Capturar -Dexec.args="../../capturas datos"
# 2) Tomar las capturas 01 a 24
mvn -q compile exec:java -Dexec.mainClass=Capturar -Dexec.args="../../capturas capturas"
```

Usa el usuario de desarrollo por defecto de OpenXava (`admin`/`admin`). El modo `capturas` crea una cita adicional (captura 18 a 21), así que si se ejecuta dos veces el listado de citas tendrá una cita más.
