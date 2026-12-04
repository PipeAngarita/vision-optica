package com.magmasoft.vision.web;

import com.magmasoft.vision.modelo.Usuario;
import com.magmasoft.vision.seguridad.FiltroAutenticacion;
import com.magmasoft.vision.seguridad.LimitadorIntentos;
import com.magmasoft.vision.servicio.AutenticacionServicio;
import com.magmasoft.vision.servicio.ServicioException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Controlador de autenticacion (login / logout).
 *
 * Capa: Web (presentacion). Patron: MVC — el servlet actua como controlador,
 * delega la logica al servicio y reenvia el resultado a la vista JSP.
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
@WebServlet({"/login", "/logout"})
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final LimitadorIntentos LIMITADOR = new LimitadorIntentos();

    private final transient AutenticacionServicio autenticacionServicio = new AutenticacionServicio();

    /** Muestra el formulario de acceso, o cierra la sesion si la ruta es /logout. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getServletPath().equals("/logout")) {
            HttpSession sesion = request.getSession(false);
            if (sesion != null) {
                sesion.invalidate();   // Se destruye la sesion completa
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    /** Procesa las credenciales enviadas desde el formulario. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String usuario = request.getParameter("usuario");
        String clave = request.getParameter("clave");
        String claveLimite = (usuario == null ? "" : usuario.trim().toLowerCase()) + "|" + request.getRemoteAddr();

        if (LIMITADOR.estaBloqueado(claveLimite)) {
            LOG.warning(() -> "Ingreso bloqueado por intentos fallidos: usuario=" + usuario);
            request.setAttribute("error", "Demasiados intentos fallidos. Intente de nuevo en "
                    + LIMITADOR.minutosRestantes(claveLimite) + " minutos.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        try {
            Optional<Usuario> autenticado = autenticacionServicio.autenticar(usuario, clave);

            if (autenticado.isPresent()) {
                LIMITADOR.registrarExito(claveLimite);
                LOG.info(() -> "Ingreso correcto: usuario=" + usuario);
                // Se renueva la sesion para prevenir fijacion de sesion (session fixation)
                HttpSession anterior = request.getSession(false);
                if (anterior != null) {
                    anterior.invalidate();
                }
                HttpSession sesion = request.getSession(true);
                sesion.setAttribute(FiltroAutenticacion.ATRIBUTO_USUARIO, autenticado.get());
                sesion.setMaxInactiveInterval(30 * 60);   // 30 minutos de inactividad

                response.sendRedirect(request.getContextPath() + "/dashboard");
            } else {
                LIMITADOR.registrarFallo(claveLimite);
                LOG.warning(() -> "Ingreso fallido: usuario=" + usuario);
                // Mensaje generico: no revela si fallo el usuario o la clave
                request.setAttribute("error", "Usuario o contraseña incorrectos.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
            }

        } catch (ServicioException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
