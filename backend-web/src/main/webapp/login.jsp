<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- login.jsp — Capa de presentación — MagmaSoft VISION — GA8-220501096-AA1-EV01 --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>VISION Óptica - Iniciar sesión</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
</head>
<body>
<div class="card">
    <h1>VISION</h1>
    <p class="tagline">Sistema de gestión para óptica</p>

    <c:if test="${not empty error}"><div class="alerta-error"><c:out value="${error}"/></div></c:if>

    <form action="${pageContext.request.contextPath}/login" method="post">
        <label for="usuario">Usuario</label>
        <input type="text" id="usuario" name="usuario" placeholder="Ingrese su usuario" required autofocus>

        <label for="clave">Contraseña</label>
        <input type="password" id="clave" name="clave" placeholder="••••••••" required>

        <button type="submit" class="btn-primary">Ingresar al sistema</button>
    </form>
</div>
</body>
</html>
