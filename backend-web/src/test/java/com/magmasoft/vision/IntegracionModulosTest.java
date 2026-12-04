package com.magmasoft.vision;

import com.magmasoft.vision.modelo.Notificacion;
import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.modelo.Usuario;
import com.magmasoft.vision.servicio.*;
import org.junit.AfterClass;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Pruebas de integracion entre los modulos del sistema.
 *
 * A diferencia de las pruebas unitarias, estas SI acceden a la base de datos
 * y verifican que los modulos de Seguridad, Pedidos y Notificaciones
 * funcionen correctamente de forma conjunta.
 *
 * Los metodos se ejecutan en orden alfabetico (FixMethodOrder) para respetar
 * el flujo del caso de uso completo.
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class IntegracionModulosTest {

    private static final PedidoServicio PEDIDOS = new PedidoServicio();
    private static final NotificacionServicio NOTIFICACIONES = new NotificacionServicio();
    private static final AutenticacionServicio AUTENTICACION = new AutenticacionServicio();

    private static final String USUARIO_PRUEBA = "prueba_integracion";
    private static final String CLAVE_PRUEBA = "ClaveSegura2026";

    /** Se omiten estas pruebas si no hay base de datos disponible (por ejemplo, sin VISION_DB_CLAVE). */
    @BeforeClass
    public static void verificarBaseDeDatos() {
        boolean disponible;
        try (java.sql.Connection cn = com.magmasoft.vision.util.ConexionBD.abrir()) {
            disponible = cn.isValid(2);
        } catch (Exception e) {
            disponible = false;
        }
        BD_OK = disponible;
        Assume.assumeTrue("Base de datos no disponible: se omiten las pruebas de integracion", disponible);
    }

    private static boolean BD_OK;
    private static int idPedido;
    private static int idNotificacion;

    // ══════════ PASO 1: Modulo de Seguridad ══════════

    @Test
    public void paso01_registrarYAutenticarUsuario() throws ServicioException {
        int id = AUTENTICACION.registrar(USUARIO_PRUEBA, CLAVE_PRUEBA,
                "Usuario de Integracion", Usuario.Rol.ADMINISTRADOR);
        assertTrue("El usuario debe registrarse con un id valido", id > 0);

        Optional<Usuario> autenticado = AUTENTICACION.autenticar(USUARIO_PRUEBA, CLAVE_PRUEBA);
        assertTrue("El usuario debe autenticarse con la clave correcta", autenticado.isPresent());
        assertTrue("Debe reconocerse el rol administrador", autenticado.get().esAdministrador());

        assertFalse("Una clave incorrecta no debe autenticar",
                AUTENTICACION.autenticar(USUARIO_PRUEBA, "claveErronea").isPresent());
    }

    // ══════════ PASO 2: Modulo de Pedidos ══════════

    @Test
    public void paso02_registrarPedido() throws ServicioException {
        Pedido pedido = new Pedido("Cliente Integracion", "300-555-9999",
                "integracion@correo.com", Pedido.TipoLente.PROGRESIVO,
                "Dra. Prueba", LocalDate.now().plusDays(7), Pedido.Estado.EN_PROCESO);

        idPedido = PEDIDOS.registrar(pedido);
        assertTrue("El pedido debe registrarse con un id valido", idPedido > 0);

        Optional<Pedido> guardado = PEDIDOS.buscar(idPedido);
        assertTrue("El pedido debe poder recuperarse", guardado.isPresent());
        assertEquals("Cliente Integracion", guardado.get().getClienteNombre());
        assertEquals(Pedido.Estado.EN_PROCESO, guardado.get().getEstado());
    }

    // ══════════ PASO 3: Regla de negocio que cruza modulos ══════════

    @Test
    public void paso03_noSePuedeNotificarUnPedidoQueNoEstaListo() throws ServicioException {
        try {
            NOTIFICACIONES.notificarPedidoListo(idPedido, Notificacion.Canal.EMAIL);
            fail("Debio rechazar la notificacion: el pedido esta EN_PROCESO");
        } catch (ServicioException e) {
            assertTrue("El mensaje debe explicar la regla incumplida",
                    e.getMessage().contains("LISTO"));
        }
    }

    // ══════════ PASO 4: Avance de estado ══════════

    @Test
    public void paso04_cambiarEstadoDelPedidoAListo() throws ServicioException {
        assertTrue(PEDIDOS.cambiarEstado(idPedido, Pedido.Estado.LISTO));

        Pedido actualizado = PEDIDOS.buscar(idPedido).orElseThrow(AssertionError::new);
        assertEquals(Pedido.Estado.LISTO, actualizado.getEstado());
        assertTrue("Ahora el pedido si puede notificarse", actualizado.puedeNotificarse());
    }

    // ══════════ PASO 5: INTEGRACION Pedidos → Notificaciones ══════════

    @Test
    public void paso05_notificarPedidoListoTomandoDatosDelPedido() throws ServicioException {
        idNotificacion = NOTIFICACIONES.notificarPedidoListo(idPedido, Notificacion.Canal.EMAIL);
        assertTrue("La notificacion debe generarse", idNotificacion > 0);

        List<Notificacion> delPedido = NOTIFICACIONES.listarPorPedido(idPedido);
        assertEquals("Debe existir una notificacion ligada al pedido", 1, delPedido.size());

        Notificacion n = delPedido.get(0);
        assertEquals("Debe heredar el nombre del cliente del pedido",
                "Cliente Integracion", n.getClienteNombre());
        assertEquals("Debe usar el correo del pedido como contacto",
                "integracion@correo.com", n.getClienteContacto());
        assertEquals(Notificacion.Tipo.LENTE_LISTO, n.getTipo());
        assertEquals("Debe conservar la trazabilidad con el pedido",
                Integer.valueOf(idPedido), n.getPedidoId());
        assertTrue("El mensaje debe mencionar el tipo de lente del pedido",
                n.getMensaje().toLowerCase().contains("progresivo"));
    }

    // ══════════ PASO 6: Consulta del historial ══════════

    @Test
    public void paso06_laNotificacionApareceEnElHistorialPorCanal() throws ServicioException {
        List<Notificacion> porEmail = NOTIFICACIONES.listarPorCanal(Notificacion.Canal.EMAIL);
        assertTrue("El historial de EMAIL no debe estar vacio", porEmail.size() > 0);

        boolean encontrada = porEmail.stream().anyMatch(n -> n.getId() == idNotificacion);
        assertTrue("La notificacion generada debe aparecer en el historial", encontrada);
    }

    // ══════════ PASO 7: Cierre del flujo ══════════

    @Test
    public void paso07_entregarPedidoYValidarQueNoRetrocede() throws ServicioException {
        assertTrue(PEDIDOS.cambiarEstado(idPedido, Pedido.Estado.ENTREGADO));

        try {
            PEDIDOS.cambiarEstado(idPedido, Pedido.Estado.EN_PROCESO);
            fail("Un pedido ENTREGADO no debe poder retroceder de estado");
        } catch (ServicioException e) {
            assertTrue(e.getMessage().contains("No se puede pasar"));
        }
    }

    /** Limpia los datos creados por la prueba para no dejar residuos. */
    @AfterClass
    public static void limpiar() throws Exception {
        if (!BD_OK) {
            return;
        }
        if (idPedido > 0) {
            // La notificacion queda con pedido_id = NULL por la FK ON DELETE SET NULL
            PEDIDOS.eliminar(idPedido);
        }
        try (java.sql.Connection cn = com.magmasoft.vision.util.ConexionBD.abrir();
             java.sql.PreparedStatement ps = cn.prepareStatement("DELETE FROM usuario WHERE usuario = ?")) {
            ps.setString(1, USUARIO_PRUEBA);
            ps.executeUpdate();
        }
        try (java.sql.Connection cn = com.magmasoft.vision.util.ConexionBD.abrir();
             java.sql.PreparedStatement ps = cn.prepareStatement("DELETE FROM notificacion WHERE id = ?")) {
            ps.setInt(1, idNotificacion);
            ps.executeUpdate();
        }
    }
}
