package com.magmasoft.vision.seguridad;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Filtro de proteccion contra CSRF (falsificacion de peticiones entre sitios).
 *
 * Genera un token aleatorio por sesion y exige que toda peticion POST lo traiga
 * en el parametro "_csrf". Las vistas lo incluyen en un campo oculto de cada
 * formulario. El inicio de sesion se excluye porque todavia no hay sesion.
 *
 * Patron aplicado: Intercepting Filter. Capa: Web / presentacion (transversal).
 * MagmaSoft VISION
 */
@WebFilter("/*")
public class FiltroCsrf implements Filter {

    /** Nombre del atributo de sesion y del parametro del formulario. */
    public static final String ATRIBUTO_TOKEN = "csrfToken";
    /** Nombre del campo oculto enviado por los formularios. */
    public static final String PARAMETRO = "_csrf";

    private static final SecureRandom ALEATORIO = new SecureRandom();

    @Override
    public void init(FilterConfig config) {
        // Sin configuracion adicional
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest peticion = (HttpServletRequest) request;
        HttpServletResponse respuesta = (HttpServletResponse) response;
        HttpSession sesion = peticion.getSession(false);

        if (sesion != null && sesion.getAttribute(ATRIBUTO_TOKEN) == null) {
            sesion.setAttribute(ATRIBUTO_TOKEN, generarToken());
        }

        String ruta = peticion.getRequestURI().substring(peticion.getContextPath().length());
        if ("POST".equalsIgnoreCase(peticion.getMethod()) && sesion != null && !"/login".equals(ruta)) {
            // Se fija la codificacion antes de leer parametros para no dañar las tildes
            peticion.setCharacterEncoding("UTF-8");
            String esperado = (String) sesion.getAttribute(ATRIBUTO_TOKEN);
            String recibido = peticion.getParameter(PARAMETRO);
            if (!tokensIguales(esperado, recibido)) {
                respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Solicitud no valida");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Sin recursos que liberar
    }

    /** Genera un token de 256 bits en hexadecimal. */
    private static String generarToken() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /** Comparacion en tiempo constante. */
    private static boolean tokensIguales(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
