# MagmaSoft VISION

[![CI](https://github.com/PipeAngarita/vision-optica/actions/workflows/ci.yml/badge.svg)](https://github.com/PipeAngarita/vision-optica/actions/workflows/ci.yml)
![Java 11](https://img.shields.io/badge/Java-11-orange)
![Tomcat 9](https://img.shields.io/badge/Tomcat-9-yellow)
![MariaDB](https://img.shields.io/badge/MariaDB-10.11-blue)
![Licencia MIT](https://img.shields.io/badge/licencia-MIT-green)

Sistema web para la gestión de una óptica: registra los pedidos de lentes, controla su estado desde la toma de datos hasta la entrega y avisa al cliente cuando sus lentes están listos.

Proyecto del programa Tecnología en Análisis y Desarrollo de Software (SENA), desarrollado por **Juan Felipe Angarita Rodríguez**.

![Panel principal](docs/img/dashboard.png)

## Módulos y evidencias SENA

| Módulo | Evidencia | Descripción |
|---|---|---|
| `frontend/` | GA6-220501096-AA4-EV03 | Diseño front-end (HTML, CSS y JS) |
| `backend-jdbc/pedidos/` | GA7-220501096-AA2-EV01 | Conexión JDBC y CRUD de pedidos |
| `backend-servlets/notificaciones/` | GA7-220501096-AA2-EV02 | Servlets, JSP, formularios GET y POST |
| `backend-api/` | GA7-220501096-AA5-EV03 | API REST con Servlets y Gson |
| `backend-web/` | GA8-220501096-AA1-EV01 | Integración de los módulos en una sola aplicación |

Los módulos `backend-jdbc` y `backend-servlets` son los prototipos de los que nació la aplicación integrada. `backend-web` es la versión principal y la que se despliega.

> **Base de datos:** `backend-web` y `backend-api` comparten el nombre de base `magmasoft_vision`, pero definen la tabla `notificacion` con columnas distintas (`pedido_id` frente a `id_pedido`). Use una base por aplicación, o ejecute solo uno de los dos scripts: `backend-web/src/main/resources/schema.sql` (aplicación integrada) o los scripts de `backend-jdbc` y `backend-api`.

## Funcionalidades

- **Seguridad:** inicio y cierre de sesión, contraseñas con SHA-256 y sal, bloqueo temporal tras 5 intentos fallidos, sesión de 30 minutos.
- **Pedidos:** registrar, editar, filtrar por estado y cambiar el estado (en proceso → listo → entregado). El estado solo avanza.
- **Notificaciones:** aviso de pedido listo por correo o SMS, con historial filtrable por canal.
- **Panel:** indicadores de pedidos totales, en proceso, listos y entregados.
- **Roles:** administrador y empleado.

| Pedidos | Notificaciones |
|---|---|
| ![Pedidos](docs/img/pedidos.png) | ![Notificaciones](docs/img/notificaciones.png) |

## Arquitectura

Arquitectura en capas con patrón MVC. Cada capa solo conoce a la que tiene debajo, y la lógica de negocio depende de interfaces, no de JDBC.

```mermaid
flowchart TB
    N[Navegador] --> F[Filtros: cabeceras de seguridad, CSRF, autenticación]
    F --> C[Servlets - controladores]
    C --> V[Vistas JSP / JSTL]
    C --> S[Servicios - reglas de negocio]
    S --> R[Repositorios - interfaces]
    R --> D[DAO JDBC]
    D --> B[(MariaDB)]
```

Detalle en [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md).

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 11 |
| Web | Servlets 4.0, JSP, JSTL |
| Datos | JDBC, MariaDB 10.11 |
| Construcción | Maven (empaquetado WAR) |
| Pruebas | JUnit 4 |
| Servidor | Apache Tomcat 9 |
| Contenedores | Docker y Docker Compose |
| Integración continua | GitHub Actions |

## Inicio rápido

### Con Docker (recomendado)

```bash
cp .env.example .env        # cambie las claves del archivo .env
docker compose up --build
```

Abra <http://localhost:8080/vision> e ingrese con el usuario `admin` o `empleado` y las claves que definió en `.env`.

### Sin Docker

Requisitos: Java 11, Maven 3.8+, MariaDB 10.11 y Tomcat 9.

```bash
# 1. Crear la base de datos y el usuario
mysql -u root -p < backend-web/src/main/resources/schema.sql
mysql -u root -p -e "CREATE USER 'magmasoft'@'localhost' IDENTIFIED BY '<clave>'; \
  GRANT ALL ON magmasoft_vision.* TO 'magmasoft'@'localhost';"

# 2. Variables de entorno
export VISION_DB_CLAVE=<clave>
export VISION_ADMIN_CLAVE=<clave-admin>
export VISION_EMPLEADO_CLAVE=<clave-empleado>

# 3. Compilar, probar y empaquetar
cd backend-web && mvn clean package

# 4. Copiar target/vision-web.war a webapps/vision.war de Tomcat y arrancarlo
```

## Configuración

Todo se configura por variables de entorno; no hay claves en el repositorio.

| Variable | Obligatoria | Descripción |
|---|---|---|
| `VISION_DB_CLAVE` | Sí | Clave del usuario de la base de datos |
| `VISION_DB_URL` | No | Reemplaza la URL de `database.properties` |
| `VISION_DB_USUARIO` | No | Reemplaza el usuario de `database.properties` |
| `VISION_ADMIN_CLAVE` | No | Si se define, crea el usuario `admin` al arrancar |
| `VISION_EMPLEADO_CLAVE` | No | Si se define, crea el usuario `empleado` al arrancar |

## Pruebas

```bash
cd backend-web && mvn test
```

- **46 pruebas unitarias** que no necesitan base de datos: reglas de estado, validaciones, repositorio en memoria, bloqueo por intentos, filtros de seguridad y cifrado de claves.
- **7 pruebas de integración** con MariaDB real; se omiten solas si no hay base de datos disponible.

## Seguridad

Contraseñas con hash y sal, consultas parametrizadas, escape de datos en las vistas, token CSRF, cabeceras de seguridad (CSP, X-Frame-Options y otras), cookie `HttpOnly`, bloqueo por intentos fallidos y claves fuera del repositorio. Ver [docs/SEGURIDAD.md](docs/SEGURIDAD.md).

## Estructura del repositorio

```
vision-optica/
├── frontend/                 Prototipo front-end (HTML, CSS y JS)
├── backend-jdbc/pedidos/     Módulo Pedidos con JDBC (prototipo)
├── backend-servlets/
│   └── notificaciones/       Módulo Notificaciones con Servlets y JSP (prototipo)
├── backend-api/              API REST con Servlets y Gson
├── backend-web/              Aplicación web integrada (la versión principal)
│   └── src/{main,test}/
├── docs/                     Arquitectura, seguridad y decisiones
├── docker-compose.yml
└── .github/workflows/        Integración continua
```

## Documentación

- [Arquitectura](docs/ARQUITECTURA.md)
- [Seguridad](docs/SEGURIDAD.md)
- [Decisiones de diseño](docs/DECISIONES.md)
- [Cómo contribuir](CONTRIBUTING.md)
- [Historial de cambios](CHANGELOG.md)

## Próximos pasos

- Envío real de correos y SMS con un proveedor (hoy el envío queda registrado en el historial).
- Permisos distintos por rol.
- Cambiar el hash de contraseñas a PBKDF2 o Argon2.
- Paginación de listados y búsqueda por cliente.
- Publicación en un servidor en Internet.

## Licencia

[MIT](LICENSE) © 2026 Juan Felipe Angarita Rodríguez
