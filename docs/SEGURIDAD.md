# Seguridad

Controles aplicados y el riesgo que cubre cada uno (referencia: OWASP Top 10).

| Riesgo | Control | Dónde |
|---|---|---|
| Inyección SQL | `PreparedStatement` en todas las consultas (20 de 20) | `persistencia` |
| XSS | Escape con `c:out` en todas las vistas; CSP sin scripts ni estilos en línea | JSP, `FiltroCabecerasSeguridad` |
| CSRF | Token aleatorio de 256 bits por sesión, exigido en todo POST | `FiltroCsrf` |
| Autenticación débil | Hash SHA-256 con sal aleatoria por usuario; mensaje genérico de error | `GestorClaves`, `LoginServlet` |
| Fuerza bruta | Bloqueo de 5 minutos tras 5 intentos fallidos por usuario y dirección | `LimitadorIntentos` |
| Fijación de sesión | La sesión se renueva al iniciar sesión | `LoginServlet` |
| Robo de cookie | Cookie `HttpOnly`; sin id de sesión en la URL | `web.xml` |
| Clickjacking | `X-Frame-Options: DENY` y `frame-ancestors 'none'` | `FiltroCabecerasSeguridad` |
| Secretos en el código | Clave de BD y claves iniciales por variables de entorno | `ConexionBD`, `.env.example` |
| Datos en caché | `Cache-Control: no-store` | `FiltroCabecerasSeguridad` |
| Acceso sin sesión | Filtro de autenticación en todas las rutas | `FiltroAutenticacion` |

## Limitaciones conocidas

- SHA-256 con sal es aceptable, pero un algoritmo lento (PBKDF2, bcrypt o Argon2) resiste mejor un ataque sobre una base filtrada. Está en los próximos pasos.
- El login no lleva token CSRF porque todavía no existe sesión; el bloqueo por intentos reduce el riesgo.
- No hay permisos distintos por rol: administrador y empleado ven lo mismo.
- El bloqueo por intentos vive en memoria: se reinicia si se reinicia el servidor y no se comparte entre varios servidores.
- El tráfico debe ir por HTTPS en producción (se configura en el servidor o en un proxy).
