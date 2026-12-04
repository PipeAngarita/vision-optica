package com.magmasoft.vision.seguridad;

import com.magmasoft.vision.modelo.Usuario;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Filtro de autenticacion del sistema.
 *
 * Mecanismo de seguridad de la capa web: intercepta todas las peticiones e
 * impide el acceso a los modulos internos si no existe una sesion iniciada.
 * Las rutas publicas (login, recursos estaticos) se declaran como excepciones.
 *
 * Patron aplicado: Intercepting Filter.
 * Capa: Web / presentacion (transversal).
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
@WebFilter("/*")
public class FiltroAutenticacion implements Filter {

    /** Atributo de sesion donde se guarda el usuario autenticado. */
    public static final String ATRIBUTO_USUARIO = "usuarioSesion";

    /** Rutas accesibles sin autenticacion. */
    private static final List<String> RUTAS_PUBLICAS = Arrays.asList(
            "/login", "/login.jsp", "/css/", "/js/", "/img/"
    );

    @Override
    public void init(FilterConfig config) {
        // Sin configuracion adicional
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest peticion = (HttpServletRequest) request;
        HttpServletResponse respuesta = (HttpServletResponse) response;

        String ruta = peticion.getRequestURI().substring(peticion.getContextPath().length());

        if (esRutaPublica(ruta) || tieneSesionValida(peticion)) {
            chain.doFilter(request, response);
        } else {
            // Sin sesion: se redirige al login
            respuesta.sendRedirect(peticion.getContextPath() + "/login");
        }
    }

    @Override
    public void destroy() {
        // Sin recursos que liberar
    }

    /** Determina si la ruta solicitada no requiere autenticacion. */
    private boolean esRutaPublica(String ruta) {
        if ("/".equals(ruta) || ruta.isEmpty()) {
            return false;
        }
        return RUTAS_PUBLICAS.stream().anyMatch(ruta::startsWith);
    }

    /** Verifica que exista una sesion con un usuario autenticado. */
    private boolean tieneSesionValida(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        return sesion != null && sesion.getAttribute(ATRIBUTO_USUARIO) instanceof Usuario;
    }
}
