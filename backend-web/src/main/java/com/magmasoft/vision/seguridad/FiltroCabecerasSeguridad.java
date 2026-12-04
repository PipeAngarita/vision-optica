package com.magmasoft.vision.seguridad;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Agrega cabeceras HTTP de seguridad a todas las respuestas.
 *
 * - Content-Security-Policy: solo permite recursos del propio sitio y bloquea
 *   scripts incrustados, lo que limita el efecto de un XSS.
 * - X-Frame-Options / frame-ancestors: impide incrustar el sitio en otro (clickjacking).
 * - X-Content-Type-Options: evita que el navegador adivine el tipo de archivo.
 * - Referrer-Policy: no envia la direccion de origen a otros sitios.
 * - Cache-Control: las paginas con datos de clientes no se guardan en cache.
 */
@WebFilter("/*")
public class FiltroCabecerasSeguridad implements Filter {

    /** Politica de contenido aplicada. */
    public static final String CSP =
            "default-src 'self'; style-src 'self'; img-src 'self' data:; "
            + "frame-ancestors 'none'; form-action 'self'; base-uri 'self'";

    @Override
    public void init(FilterConfig config) {
        // Sin configuracion
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse r = (HttpServletResponse) response;
        r.setHeader("Content-Security-Policy", CSP);
        r.setHeader("X-Frame-Options", "DENY");
        r.setHeader("X-Content-Type-Options", "nosniff");
        r.setHeader("Referrer-Policy", "no-referrer");
        r.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Sin recursos
    }
}
