# backend-web – Aplicación web integrada

Aplicación completa de **MagmaSoft VISION**: integra los módulos de Seguridad, Pedidos y Notificaciones sobre una sola base de datos MariaDB, con vistas JSP.

Evidencia: GA8-220501096-AA1-EV01 (integración de módulos). Versión actual: 1.1.0.

## Ejecutar con pruebas

Desde esta carpeta:

```bash
export VISION_DB_CLAVE=<clave>          # obligatoria
mvn clean package                       # compila, prueba y genera target/vision-web.war
```

Para correrla completa con base de datos y servidor, use Docker desde la raíz del repositorio (ver el [README principal](../README.md)).

## Contenido

| Ruta | Descripción |
|---|---|
| `src/main/java/.../modelo` | Entidades: Pedido, Notificacion, Usuario |
| `src/main/java/.../persistencia` | Interfaces de repositorio y DAO JDBC |
| `src/main/java/.../servicio` | Reglas de negocio |
| `src/main/java/.../web` | Servlets (controladores) |
| `src/main/java/.../seguridad` | Filtros CSRF, autenticación y cabeceras; hash de claves; límite de intentos |
| `src/main/webapp` | Vistas JSP, CSS y `web.xml` |
| `src/main/resources/schema.sql` | Esquema de la base de datos `magmasoft_vision` |
| `src/test` | 53 pruebas JUnit (46 sin base de datos) |
