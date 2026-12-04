# Historial de cambios

## [1.1.0] - 2026-11-26
### Agregado
- Edición de pedidos y botón «Marcar entregado».
- Filtros por estado (pedidos) y por canal (notificaciones) en pantalla.
- Protección CSRF con token por sesión.
- Cabeceras de seguridad: CSP, X-Frame-Options, X-Content-Type-Options, Referrer-Policy y Cache-Control.
- Bloqueo temporal tras 5 intentos fallidos de ingreso.
- Registro de auditoría (ingresos y cambios de estado).
- Validación de teléfono, correo y longitudes.
- Interfaces `PedidoRepositorio` y `NotificacionRepositorio`.
- Creación automática de usuarios iniciales al arrancar.
- Docker, Docker Compose e integración continua con GitHub Actions.
- 26 pruebas nuevas (53 en total).
- Documentación: README, arquitectura, seguridad y decisiones de diseño.

### Cambiado
- La clave de la base de datos y las claves iniciales pasan a variables de entorno.
- Las vistas escapan todos los datos y ya no usan estilos en línea.
- Textos de la interfaz con tildes.

### Corregido
- Controlador JDBC distinto entre `pom.xml` y `database.properties`.
- Advertencias de compilación y mensajes de depuración.

## [1.0.0] - 2026-10-13
- Primera versión: seguridad, pedidos y notificaciones con JSP, JDBC y MariaDB.
