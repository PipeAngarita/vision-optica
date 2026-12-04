<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- dashboard.jsp — Capa de presentación — MagmaSoft VISION — GA8-220501096-AA1-EV01 --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>VISION Óptica - Panel principal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css">
</head>
<body>

<nav class="sidebar">
    <div class="sidebar-logo"><span>VISION</span></div>
    <a class="nav-item active" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/pedidos">Pedidos</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/notificaciones">Notificaciones</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/logout">Cerrar sesión</a>
</nav>

<main class="content">
    <div class="topbar">
        <h1>Panel principal</h1>
        <span>Bienvenido, <c:out value="${sessionScope.usuarioSesion.nombreCompleto}"/></span>
    </div>

    <div class="stats">
        <div class="stat-card"><span class="stat-value"><c:out value="${totalPedidos}"/></span><span>Pedidos totales</span></div>
        <div class="stat-card"><span class="stat-value"><c:out value="${enProceso}"/></span><span>En proceso</span></div>
        <div class="stat-card"><span class="stat-value"><c:out value="${listos}"/></span><span>Listos</span></div>
        <div class="stat-card"><span class="stat-value"><c:out value="${entregados}"/></span><span>Entregados</span></div>
    </div>

    <table>
        <thead>
        <tr><th>Cliente</th><th>Tipo de lente</th><th>Estado</th><th>Fecha estimada</th></tr>
        </thead>
        <tbody>
        <c:forEach var="p" items="${pedidosRecientes}">
            <tr>
                <td><c:out value="${p.clienteNombre}"/></td>
                <td><c:out value="${p.tipoLente}"/></td>
                <td><span class="badge badge-${p.estado}"><c:out value="${p.estado}"/></span></td>
                <td><c:out value="${p.fechaEstimada}"/></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>
</body>
</html>
