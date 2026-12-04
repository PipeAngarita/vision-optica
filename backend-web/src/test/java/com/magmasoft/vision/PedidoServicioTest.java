package com.magmasoft.vision;

import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.modelo.Pedido.Estado;
import com.magmasoft.vision.modelo.Pedido.TipoLente;
import com.magmasoft.vision.servicio.PedidoServicio;
import com.magmasoft.vision.servicio.ServicioException;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.*;

/**
 * Pruebas unitarias de las reglas de negocio del modulo de Pedidos.
 *
 * Se validan las transiciones de estado y las validaciones de datos sin
 * tocar la base de datos, ejercitando unicamente la capa de servicio.
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class PedidoServicioTest {

    private PedidoServicio servicio;

    @Before
    public void prepararEscenario() {
        servicio = new PedidoServicio();
    }

    // ───────────────── Transiciones de estado ─────────────────

    @Test
    public void deEnProcesoSePuedePasarAListo() {
        assertTrue(servicio.esTransicionValida(Estado.EN_PROCESO, Estado.LISTO));
    }

    @Test
    public void deListoSePuedePasarAEntregado() {
        assertTrue(servicio.esTransicionValida(Estado.LISTO, Estado.ENTREGADO));
    }

    @Test
    public void noSePuedeRetrocederDeListoAEnProceso() {
        assertFalse("El estado no debe retroceder",
                servicio.esTransicionValida(Estado.LISTO, Estado.EN_PROCESO));
    }

    @Test
    public void unPedidoEntregadoNoCambiaDeEstado() {
        assertFalse(servicio.esTransicionValida(Estado.ENTREGADO, Estado.LISTO));
        assertFalse(servicio.esTransicionValida(Estado.ENTREGADO, Estado.EN_PROCESO));
    }

    @Test
    public void mantenerElMismoEstadoEsValido() {
        assertTrue(servicio.esTransicionValida(Estado.EN_PROCESO, Estado.EN_PROCESO));
    }

    // ───────────────── Reglas del modelo ─────────────────

    @Test
    public void soloUnPedidoListoPuedeNotificarse() {
        Pedido pedido = pedidoValido();

        pedido.setEstado(Estado.EN_PROCESO);
        assertFalse(pedido.puedeNotificarse());

        pedido.setEstado(Estado.LISTO);
        assertTrue(pedido.puedeNotificarse());

        pedido.setEstado(Estado.ENTREGADO);
        assertFalse(pedido.puedeNotificarse());
    }

    // ───────────────── Validaciones de datos ─────────────────

    @Test(expected = ServicioException.class)
    public void registrarSinNombreDeClienteLanzaExcepcion() throws ServicioException {
        Pedido pedido = pedidoValido();
        pedido.setClienteNombre("   ");
        servicio.registrar(pedido);
    }

    @Test(expected = ServicioException.class)
    public void registrarSinTelefonoLanzaExcepcion() throws ServicioException {
        Pedido pedido = pedidoValido();
        pedido.setClienteTelefono(null);
        servicio.registrar(pedido);
    }

    @Test(expected = ServicioException.class)
    public void registrarConCorreoInvalidoLanzaExcepcion() throws ServicioException {
        Pedido pedido = pedidoValido();
        pedido.setClienteCorreo("correo-sin-arroba");
        servicio.registrar(pedido);
    }

    @Test(expected = ServicioException.class)
    public void registrarPedidoNuloLanzaExcepcion() throws ServicioException {
        servicio.registrar(null);
    }

    @Test(expected = ServicioException.class)
    public void actualizarSinIdentificadorLanzaExcepcion() throws ServicioException {
        Pedido pedido = pedidoValido();
        pedido.setId(0);
        servicio.actualizar(pedido);
    }

    /** Construye un pedido con datos validos, usado como base en las pruebas. */
    private Pedido pedidoValido() {
        return new Pedido("Ana Garcia", "310-555-0101", "ana@correo.com",
                TipoLente.BIFOCAL, "Dra. Martinez", LocalDate.now().plusDays(10), Estado.EN_PROCESO);
    }
}
