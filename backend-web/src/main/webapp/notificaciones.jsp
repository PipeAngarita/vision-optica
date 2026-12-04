<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- notificaciones.jsp — Capa de presentación — MagmaSoft VISION --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>VISION Óptica - Notificaciones</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/notificaciones.css">
</head>
<body>

<nav class="sidebar">
    <div class="sidebar-logo"><span>VISION</span></div>
    <a class="nav-item" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/pedidos">Pedidos</a>
    <a class="nav-item active" href="${pageContext.request.contextPath}/notificaciones">Notificaciones</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/logout">Cerrar sesión</a>
</nav>

<main class="content">
    <h1>Notificaciones</h1>
    <c:if test="${not empty error}"><div class="alerta-error"><c:out value="${error}"/></div></c:if>
    <c:if test="${param.exito == '1'}"><div class="alerta-ok">Notificación registrada correctamente.</div></c:if>

    <section class="card">
        <h2>Notificar pedido listo (integración con Pedidos)</h2>
        <form action="${pageContext.request.contextPath}/notificaciones" method="post">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="accion" value="notificarPedido">
            <label>Pedido listo para notificar</label>
            <select name="pedidoId" required>
                <c:forEach var="p" items="${pedidosListos}">
                    <option value="${p.id}">#<c:out value="${p.id}"/> - <c:out value="${p.clienteNombre}"/></option>
                </c:forEach>
            </select>
            <label>Canal</label>
            <select name="canal">
                <option value="EMAIL">Correo electrónico</option>
                <option value="SMS">SMS</option>
            </select>
            <button type="submit" class="btn-primary">Enviar notificación</button>
        </form>
    </section>

    <section class="card">
        <h2>Historial</h2>
        <div class="filtros">
            <a href="${pageContext.request.contextPath}/notificaciones" class="${empty filtroCanal ? 'activo' : ''}">Todos</a>
            <a href="${pageContext.request.contextPath}/notificaciones?canal=EMAIL" class="${filtroCanal == 'EMAIL' ? 'activo' : ''}">Correo electrónico</a>
            <a href="${pageContext.request.contextPath}/notificaciones?canal=SMS" class="${filtroCanal == 'SMS' ? 'activo' : ''}">SMS</a>
        </div>
        <table>
            <thead><tr><th>Cliente</th><th>Tipo</th><th>Canal</th><th>Pedido</th><th>Fecha</th></tr></thead>
            <tbody>
            <c:forEach var="n" items="${historial}">
                <tr>
                    <td><c:out value="${n.clienteNombre}"/></td>
                    <td><c:out value="${n.tipo}"/></td>
                    <td><span class="badge"><c:out value="${n.canal}"/></span></td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty n.pedidoId}">#<c:out value="${n.pedidoId}"/></c:when>
                            <c:otherwise>—</c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${n.fechaEnvioFormateada}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>
</main>
</body>
</html>
