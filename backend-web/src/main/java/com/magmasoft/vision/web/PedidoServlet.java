package com.magmasoft.vision.web;

import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.servicio.PedidoServicio;
import com.magmasoft.vision.servicio.ServicioException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador del modulo de Pedidos.
 *
 * Capa: Web (presentacion). Patron: MVC + Front Controller por accion.
 * Delega toda la logica a PedidoServicio y nunca accede directamente al DAO.
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient PedidoServicio pedidoServicio = new PedidoServicio();

    /** Lista los pedidos, con filtro opcional por estado (?estado=LISTO). */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filtroEstado = request.getParameter("estado");

        try {
            String editar = request.getParameter("editar");
            if (editar != null && !editar.isEmpty()) {
                pedidoServicio.buscar(Integer.parseInt(editar))
                        .ifPresent(p -> request.setAttribute("pedidoEdicion", p));
            }

            List<Pedido> pedidos;
            if (filtroEstado != null && !filtroEstado.isEmpty()) {
                pedidos = pedidoServicio.listarPorEstado(Pedido.Estado.valueOf(filtroEstado));
            } else {
                pedidos = pedidoServicio.listar();
            }

            request.setAttribute("pedidos", pedidos);
            request.setAttribute("filtroEstado", filtroEstado);

        } catch (ServicioException | IllegalArgumentException e) {
            request.setAttribute("error", "No fue posible cargar los pedidos.");
        }

        request.getRequestDispatcher("/pedidos.jsp").forward(request, response);
    }

    /** Procesa el registro de un nuevo pedido o el cambio de estado de uno existente. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        try {
            if ("cambiarEstado".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Pedido.Estado nuevoEstado = Pedido.Estado.valueOf(request.getParameter("nuevoEstado"));
                pedidoServicio.cambiarEstado(id, nuevoEstado);

            } else if ("actualizar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Pedido pedido = pedidoServicio.buscar(id).orElseThrow(
                        () -> new ServicioException("El pedido " + id + " no existe."));
                llenarDatos(pedido, request);
                pedidoServicio.actualizar(pedido);

            } else {
                Pedido pedido = new Pedido();
                llenarDatos(pedido, request);
                pedido.setEstado(Pedido.Estado.EN_PROCESO);

                pedidoServicio.registrar(pedido);
            }

            // Patron Post/Redirect/Get: evita reenvios al recargar la pagina
            response.sendRedirect(request.getContextPath() + "/pedidos?exito=1");

        } catch (ServicioException e) {
            request.setAttribute("error", e.getMessage());
            doGet(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", "Los datos enviados no son válidos.");
            doGet(request, response);
        }
    }

    /** Copia al pedido los datos del formulario (registro y edicion). */
    private void llenarDatos(Pedido pedido, HttpServletRequest request) {
        pedido.setClienteNombre(request.getParameter("clienteNombre"));
        pedido.setClienteTelefono(request.getParameter("clienteTelefono"));
        pedido.setClienteCorreo(request.getParameter("clienteCorreo"));
        pedido.setTipoLente(Pedido.TipoLente.valueOf(request.getParameter("tipoLente")));
        pedido.setMedicoTratante(request.getParameter("medicoTratante"));

        String fecha = request.getParameter("fechaEstimada");
        pedido.setFechaEstimada(fecha != null && !fecha.isEmpty() ? LocalDate.parse(fecha) : null);
    }
}
