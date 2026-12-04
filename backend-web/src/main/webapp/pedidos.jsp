<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- pedidos.jsp — Capa de presentación — MagmaSoft VISION --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>VISION Óptica - Pedidos</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pedidos.css">
</head>
<body>

<nav class="sidebar">
    <div class="sidebar-logo"><span>VISION</span></div>
    <a class="nav-item" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
    <a class="nav-item active" href="${pageContext.request.contextPath}/pedidos">Pedidos</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/notificaciones">Notificaciones</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/logout">Cerrar sesión</a>
</nav>

<main class="content">
    <h1>Gestión de pedidos</h1>
    <c:if test="${not empty error}"><div class="alerta-error"><c:out value="${error}"/></div></c:if>
    <c:if test="${param.exito == '1'}"><div class="alerta-ok">Operación realizada correctamente.</div></c:if>

    <section class="card">
        <c:choose>
            <c:when test="${not empty pedidoEdicion}"><h2>Editar pedido #<c:out value="${pedidoEdicion.id}"/></h2></c:when>
            <c:otherwise><h2>Registrar nuevo pedido</h2></c:otherwise>
        </c:choose>
        <form action="${pageContext.request.contextPath}/pedidos" method="post">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <c:if test="${not empty pedidoEdicion}">
                <input type="hidden" name="accion" value="actualizar">
                <input type="hidden" name="id" value="<c:out value='${pedidoEdicion.id}'/>">
            </c:if>
            <label>Cliente</label>
            <input type="text" name="clienteNombre" value="<c:out value='${pedidoEdicion.clienteNombre}'/>" required>
            <label>Teléfono</label>
            <input type="text" name="clienteTelefono" value="<c:out value='${pedidoEdicion.clienteTelefono}'/>" required>
            <label>Correo</label>
            <input type="email" name="clienteCorreo" value="<c:out value='${pedidoEdicion.clienteCorreo}'/>">
            <label>Tipo de lente</label>
            <select name="tipoLente">
                <option value="MONOFOCAL" ${pedidoEdicion.tipoLente == 'MONOFOCAL' ? 'selected' : ''}>Monofocal</option>
                <option value="BIFOCAL" ${pedidoEdicion.tipoLente == 'BIFOCAL' ? 'selected' : ''}>Bifocal</option>
                <option value="PROGRESIVO" ${pedidoEdicion.tipoLente == 'PROGRESIVO' ? 'selected' : ''}>Progresivo</option>
            </select>
            <label>Médico tratante</label>
            <input type="text" name="medicoTratante" value="<c:out value='${pedidoEdicion.medicoTratante}'/>">
            <label>Fecha estimada</label>
            <input type="date" name="fechaEstimada" value="<c:out value='${pedidoEdicion.fechaEstimada}'/>">
            <c:choose>
                <c:when test="${not empty pedidoEdicion}">
                    <button type="submit" class="btn-primary">Guardar cambios</button>
                    <a class="btn-sec" href="${pageContext.request.contextPath}/pedidos">Cancelar</a>
                </c:when>
                <c:otherwise><button type="submit" class="btn-primary">Registrar pedido</button></c:otherwise>
            </c:choose>
        </form>
    </section>

    <section class="card">
        <h2>Lista de pedidos</h2>
        <div class="filtros">
            <a href="${pageContext.request.contextPath}/pedidos" class="${empty filtroEstado ? 'activo' : ''}">Todos</a>
            <a href="${pageContext.request.contextPath}/pedidos?estado=EN_PROCESO" class="${filtroEstado == 'EN_PROCESO' ? 'activo' : ''}">En proceso</a>
            <a href="${pageContext.request.contextPath}/pedidos?estado=LISTO" class="${filtroEstado == 'LISTO' ? 'activo' : ''}">Listos</a>
            <a href="${pageContext.request.contextPath}/pedidos?estado=ENTREGADO" class="${filtroEstado == 'ENTREGADO' ? 'activo' : ''}">Entregados</a>
        </div>
        <table>
            <thead>
            <tr><th>ID</th><th>Cliente</th><th>Tipo</th><th>Estado</th><th>Acción</th></tr>
            </thead>
            <tbody>
            <c:forEach var="p" items="${pedidos}">
                <tr>
                    <td>#<c:out value="${p.id}"/></td>
                    <td><c:out value="${p.clienteNombre}"/></td>
                    <td><c:out value="${p.tipoLente}"/></td>
                    <td><span class="badge badge-${p.estado}"><c:out value="${p.estado}"/></span></td>
                    <td>
                        <c:if test="${p.estado != 'ENTREGADO'}">
                            <a href="${pageContext.request.contextPath}/pedidos?editar=${p.id}" class="btn-mini">Editar</a>
                        </c:if>
                        <c:if test="${p.estado == 'EN_PROCESO'}">
                            <form action="${pageContext.request.contextPath}/pedidos" method="post" class="inline">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="accion" value="cambiarEstado">
                                <input type="hidden" name="id" value="${p.id}">
                                <input type="hidden" name="nuevoEstado" value="LISTO">
                                <button type="submit" class="btn-mini">Marcar listo</button>
                            </form>
                        </c:if>
                        <c:if test="${p.estado == 'LISTO'}">
                            <a href="${pageContext.request.contextPath}/notificaciones" class="btn-mini">Notificar</a>
                            <form action="${pageContext.request.contextPath}/pedidos" method="post" class="inline">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="accion" value="cambiarEstado">
                                <input type="hidden" name="id" value="${p.id}">
                                <input type="hidden" name="nuevoEstado" value="ENTREGADO">
                                <button type="submit" class="btn-mini">Marcar entregado</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>
</main>
</body>
</html>
