# capimovil-seguimiento-service

Servicio de seguimiento de CapiMovil para recorridos, eventos de abordaje, incidencias y ubicacion GPS.

## Requisitos

- Java 17
- Maven Wrapper del backend para compilar y probar
- PostgreSQL
- Eureka Server activo

## Configuracion local

Variables principales:

- `SERVER_PORT`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_JWT_SECRET`
- `APP_JWT_EXPIRATION_MS`
- `EUREKA_DEFAULT_ZONE`
- `USUARIOS_SERVICE_BASE_URL`
- `TRANSPORTE_SERVICE_BASE_URL`
- `NOTIFICACIONES_SERVICE_BASE_URL`

Puerto local por defecto: `8086`.

## Ejecucion

```bash
cmd /c ..\capimovil-backend\mvnw.cmd -f ..\capimovil-seguimiento-service\pom.xml test
cmd /c ..\capimovil-backend\mvnw.cmd -f ..\capimovil-seguimiento-service\pom.xml -DskipTests package
```

## Docker

La imagen usa configuracion por variables de entorno y no contiene credenciales embebidas.
