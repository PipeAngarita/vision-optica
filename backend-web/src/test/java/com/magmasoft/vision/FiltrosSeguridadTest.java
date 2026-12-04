package com.magmasoft.vision;

import com.magmasoft.vision.seguridad.FiltroCabecerasSeguridad;
import com.magmasoft.vision.seguridad.FiltroCsrf;
import org.junit.Test;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/** Pruebas de los filtros de seguridad con objetos simulados (sin servidor). */
public class FiltrosSeguridadTest {

    private final Map<String, Object> atributos = new HashMap<>();
    private final Map<String, String> cabeceras = new HashMap<>();
    private int errorEnviado = 0;
    private boolean cadenaContinuo = false;

    private HttpSession sesion() {
        return (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{HttpSession.class},
                (p, m, a) -> {
                    if (m.getName().equals("getAttribute")) return atributos.get(a[0]);
                    if (m.getName().equals("setAttribute")) { atributos.put((String) a[0], a[1]); return null; }
                    return null;
                });
    }

    private HttpServletRequest peticion(String metodo, String ruta, boolean conSesion, String token) {
        HttpSession s = conSesion ? sesion() : null;
        return (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{HttpServletRequest.class},
                (p, m, a) -> {
                    switch (m.getName()) {
                        case "getMethod": return metodo;
                        case "getRequestURI": return "/vision" + ruta;
                        case "getContextPath": return "/vision";
                        case "getSession": return s;
                        case "getParameter": return "_csrf".equals(a[0]) ? token : null;
                        default: return null;
                    }
                });
    }

    private HttpServletResponse respuesta() {
        return (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{HttpServletResponse.class},
                (p, m, a) -> {
                    if (m.getName().equals("setHeader")) cabeceras.put((String) a[0], (String) a[1]);
                    if (m.getName().equals("sendError")) errorEnviado = (Integer) a[0];
                    return null;
                });
    }

    private FilterChain cadena() {
        return (rq, rs) -> cadenaContinuo = true;
    }

    // ───────── Cabeceras de seguridad ─────────

    @Test
    public void agregaTodasLasCabecerasDeSeguridad() throws Exception {
        new FiltroCabecerasSeguridad().doFilter(peticion("GET", "/login", false, null), respuesta(), cadena());
        assertEquals(FiltroCabecerasSeguridad.CSP, cabeceras.get("Content-Security-Policy"));
        assertEquals("DENY", cabeceras.get("X-Frame-Options"));
        assertEquals("nosniff", cabeceras.get("X-Content-Type-Options"));
        assertEquals("no-referrer", cabeceras.get("Referrer-Policy"));
        assertEquals("no-store", cabeceras.get("Cache-Control"));
        assertTrue(cadenaContinuo);
    }

    @Test
    public void laPoliticaBloqueaScriptsIncrustados() {
        assertFalse(FiltroCabecerasSeguridad.CSP.contains("unsafe-inline"));
        assertTrue(FiltroCabecerasSeguridad.CSP.contains("frame-ancestors 'none'"));
    }

    // ───────── CSRF ─────────

    @Test
    public void getGeneraElTokenEnLaSesion() throws Exception {
        new FiltroCsrf().doFilter(peticion("GET", "/pedidos", true, null), respuesta(), cadena());
        String token = (String) atributos.get(FiltroCsrf.ATRIBUTO_TOKEN);
        assertNotNull(token);
        assertEquals(64, token.length());
        assertTrue(cadenaContinuo);
    }

    @Test
    public void postSinTokenEsRechazadoConError403() throws Exception {
        atributos.put(FiltroCsrf.ATRIBUTO_TOKEN, "abc");
        new FiltroCsrf().doFilter(peticion("POST", "/pedidos", true, null), respuesta(), cadena());
        assertEquals(403, errorEnviado);
        assertFalse(cadenaContinuo);
    }

    @Test
    public void postConTokenIncorrectoEsRechazado() throws Exception {
        atributos.put(FiltroCsrf.ATRIBUTO_TOKEN, "abc");
        new FiltroCsrf().doFilter(peticion("POST", "/pedidos", true, "otro"), respuesta(), cadena());
        assertEquals(403, errorEnviado);
    }

    @Test
    public void postConTokenCorrectoContinua() throws Exception {
        atributos.put(FiltroCsrf.ATRIBUTO_TOKEN, "abc");
        new FiltroCsrf().doFilter(peticion("POST", "/pedidos", true, "abc"), respuesta(), cadena());
        assertEquals(0, errorEnviado);
        assertTrue(cadenaContinuo);
    }

    @Test
    public void elLoginNoRequiereToken() throws Exception {
        new FiltroCsrf().doFilter(peticion("POST", "/login", true, null), respuesta(), cadena());
        assertEquals(0, errorEnviado);
        assertTrue(cadenaContinuo);
    }
}
