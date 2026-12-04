# Decisiones de diseño

## 1. Java con Servlets y JSP
**Contexto:** el proyecto nace en el programa de formación, cuyo núcleo es Java, JDBC y desarrollo web con Servlets.
**Decisión:** mantener Servlets/JSP/JSTL sobre Tomcat 9.
**Consecuencia:** menos "magia" que un framework: se ve cómo funciona cada capa. Migrar a Spring Boot queda como opción futura, porque la lógica de negocio no depende de la capa web.

## 2. Arquitectura en capas con DAO
**Decisión:** separar vistas, controladores, servicios y persistencia.
**Consecuencia:** las reglas se prueban sin servidor ni navegador, y la base de datos puede cambiarse sin tocar los servicios.

## 3. Servicios que dependen de interfaces
**Decisión:** los servicios reciben `PedidoRepositorio` y `NotificacionRepositorio` por constructor.
**Consecuencia:** 46 pruebas corren sin base de datos usando un repositorio en memoria; las pruebas con MariaDB real se mantienen como integración.

## 4. Contraseñas con SHA-256 y sal
**Decisión:** hash SHA-256 con sal aleatoria de 32 caracteres por usuario, comparación en tiempo constante.
**Consecuencia:** cumple lo visto en el programa; el límite es su velocidad. Se planea PBKDF2 o Argon2.

## 5. Configuración por variables de entorno
**Decisión:** ninguna clave en el repositorio; `.env.example` documenta lo necesario.
**Consecuencia:** el mismo paquete corre en desarrollo, pruebas y producción cambiando solo el entorno.

## 6. CSRF y cabeceras como filtros
**Decisión:** implementarlos como filtros de servlet y no repartir la lógica en cada controlador.
**Consecuencia:** una sola pieza protege todas las rutas, incluidas las futuras.

## 7. Envío de notificaciones registrado, no enviado
**Decisión:** esta versión registra la notificación en el historial; el envío real requiere un proveedor externo.
**Consecuencia:** el flujo y los datos están listos; falta conectar un proveedor de correo o SMS (próximo paso).
