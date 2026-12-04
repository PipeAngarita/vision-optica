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
import java.util.List;

/**
 * Controlador del panel principal.
 *
 * Consolida indicadores provenientes del modulo de Pedidos para
 * presentarlos en la vista de inicio.
 *
 * Capa: Web (presentacion). Patron: MVC.
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
@WebServlet({"/dashboard", ""})
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient PedidoServicio pedidoServicio = new PedidoServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<Pedido> todos = pedidoServicio.listar();

            request.setAttribute("totalPedidos", todos.size());
            request.setAttribute("enProceso", pedidoServicio.contar(Pedido.Estado.EN_PROCESO));
            request.setAttribute("listos", pedidoServicio.contar(Pedido.Estado.LISTO));
            request.setAttribute("entregados", pedidoServicio.contar(Pedido.Estado.ENTREGADO));

            // Los cinco pedidos mas recientes para la tabla del panel
            request.setAttribute("pedidosRecientes",
                    todos.size() > 5 ? todos.subList(0, 5) : todos);

        } catch (ServicioException e) {
            request.setAttribute("error", "No fue posible cargar los indicadores.");
        }

        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}
