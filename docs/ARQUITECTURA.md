# Arquitectura

## Capas

Rutas relativas a `backend-web/src/main/java/com/magmasoft/vision/`, salvo las vistas (`backend-web/src/main/webapp`).

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Presentación | `src/main/webapp` | Páginas JSP con JSTL; escapan todo dato que muestran |
| Control | `web` | Servlets: reciben la petición, llaman al servicio y eligen la vista |
| Negocio | `servicio` | Reglas: validaciones, flujo de estados, mensajes |
| Persistencia | `persistencia` | Interfaces de repositorio y su implementación JDBC (patrón DAO) |
| Transversal | `seguridad`, `util` | Filtros, hash de claves, límite de intentos, conexión |

La capa de servicio depende de `PedidoRepositorio` y `NotificacionRepositorio` (interfaces). En producción se inyectan los DAO JDBC; en las pruebas, un repositorio en memoria.

## Flujo: notificar un pedido listo

```mermaid
sequenceDiagram
    actor U as Empleado
    participant N as NotificacionServlet
    participant NS as NotificacionServicio
    participant PS as PedidoServicio
    participant DB as MariaDB
    U->>N: POST /notificaciones (pedidoId, canal, token CSRF)
    N->>NS: notificarPedidoListo(pedidoId, canal)
    NS->>PS: buscar(pedidoId)
    PS->>DB: SELECT pedido
    DB-->>PS: pedido
    PS-->>NS: pedido
    NS->>NS: validar estado LISTO y contacto del canal
    NS->>DB: INSERT notificacion
    NS-->>N: id de la notificación
    N-->>U: redirige con mensaje de éxito
```

## Modelo de datos

```mermaid
erDiagram
    USUARIO {
        int id PK
        varchar usuario UK
        char clave_hash
        char salt
        varchar nombre_completo
        enum rol
    }
    PEDIDO ||--o{ NOTIFICACION : genera
    PEDIDO {
        int id PK
        varchar cliente_nombre
        varchar cliente_telefono
        varchar cliente_correo
        enum tipo_lente
        enum estado
        date fecha_estimada
    }
    NOTIFICACION {
        int id PK
        int pedido_id FK
        enum canal
        enum tipo
        text mensaje
        timestamp fecha_envio
    }
```

## Patrones aplicados

- **MVC:** servlets como controladores, JSP como vistas, entidades como modelo.
- **DAO y repositorio:** el acceso a datos queda detrás de interfaces.
- **Singleton:** `ConexionBD` carga la configuración una sola vez.
- **Intercepting Filter:** autenticación, CSRF y cabeceras de seguridad.
- **Inyección de dependencias por constructor:** los servicios reciben sus repositorios.
