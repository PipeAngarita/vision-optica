package com.magmasoft.vision.web;

import com.magmasoft.vision.modelo.Notificacion;
import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.servicio.NotificacionServicio;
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
 * Controlador del modulo de Notificaciones.
 *
 * Expone tanto el envio manual como el envio automatico a partir de un
 * pedido listo (integracion entre modulos).
 *
 * Capa: Web (presentacion). Patron: MVC.
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
@WebServlet("/notificaciones")
public class NotificacionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient NotificacionServicio notificacionServicio = new NotificacionServicio();
    private final transient PedidoServicio pedidoServicio = new PedidoServicio();

    /** Muestra el formulario de envio y el historial de notificaciones. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filtroCanal = request.getParameter("canal");

        try {
            List<Notificacion> historial;
            if (filtroCanal != null && !filtroCanal.isEmpty()) {
                historial = notificacionServicio.listarPorCanal(Notificacion.Canal.valueOf(filtroCanal));
            } else {
                historial = notificacionServicio.listar();
            }

            // Solo los pedidos LISTOS pueden notificarse: se ofrecen en el formulario
            List<Pedido> pedidosListos = pedidoServicio.listarPorEstado(Pedido.Estado.LISTO);

            request.setAttribute("historial", historial);
            request.setAttribute("pedidosListos", pedidosListos);
            request.setAttribute("filtroCanal", filtroCanal);

        } catch (ServicioException | IllegalArgumentException e) {
            request.setAttribute("error", "No fue posible cargar las notificaciones.");
        }

        request.getRequestDispatcher("/notificaciones.jsp").forward(request, response);
    }

    /** Procesa el envio de una notificacion (manual o generada desde un pedido). */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        try {
            if ("notificarPedido".equals(accion)) {
                // INTEGRACION: el servicio toma los datos del pedido automaticamente
                int pedidoId = Integer.parseInt(request.getParameter("pedidoId"));
                Notificacion.Canal canal = Notificacion.Canal.valueOf(request.getParameter("canal"));
                notificacionServicio.notificarPedidoListo(pedidoId, canal);

            } else {
                Notificacion notificacion = new Notificacion();
                notificacion.setClienteNombre(request.getParameter("clienteNombre"));
                notificacion.setClienteContacto(request.getParameter("clienteContacto"));
                notificacion.setCanal(Notificacion.Canal.valueOf(request.getParameter("canal")));
                notificacion.setTipo(Notificacion.Tipo.valueOf(request.getParameter("tipo")));
                notificacion.setAsunto(request.getParameter("asunto"));
                notificacion.setMensaje(request.getParameter("mensaje"));

                notificacionServicio.enviar(notificacion);
            }

            response.sendRedirect(request.getContextPath() + "/notificaciones?exito=1");

        } catch (ServicioException e) {
            request.setAttribute("error", e.getMessage());
            doGet(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", "Los datos enviados no son válidos.");
            doGet(request, response);
        }
    }
}
