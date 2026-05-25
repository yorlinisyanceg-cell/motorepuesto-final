# motorepuesto

Proyecto Spring Boot + Vaadin para gestión de inventario de repuestos de motos.

## Ejecutar la aplicación web

1. Desde la raíz del proyecto:

```bat
mvn spring-boot:run
```

> Si `mvn` no está en tu PATH, usa la ruta completa al ejecutable:
>
> ```bat
> "C:\Users\ESTUDIANTES\Documents\apache-maven-3.9.16\bin\mvn.cmd" spring-boot:run
> ```

2. Abrir en el navegador:

```
http://localhost:8080
```

## Modo CLI (Spring Boot)

La aplicación también dispone de un modo de línea de comandos habilitado con el perfil `cli`:

```bat
mvn -Dspring-boot.run.profiles=cli spring-boot:run
```

> En `cmd.exe` no uses `&` como prefijo; el operador `&` es de PowerShell.

## Scripts de arranque

- `run.bat` ejecuta `spring-boot:run` con `MAVEN_HOME` o `MVN_HOME` si están definidos.
- Para perfil CLI puedes crear un script similar o ejecutar el comando anterior directamente.

## Base de datos

La conexión PostgreSQL está configurada en `src/main/resources/application.properties`.
