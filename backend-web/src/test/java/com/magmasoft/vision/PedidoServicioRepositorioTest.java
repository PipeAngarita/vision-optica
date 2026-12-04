package com.magmasoft.vision;

import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.modelo.Pedido.Estado;
import com.magmasoft.vision.modelo.Pedido.TipoLente;
import com.magmasoft.vision.servicio.PedidoServicio;
import com.magmasoft.vision.servicio.ServicioException;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/** Pruebas del servicio de pedidos con un repositorio en memoria (no usan base de datos). */
public class PedidoServicioRepositorioTest {

    private PedidoServicio servicio;

    @Before
    public void preparar() {
        servicio = new PedidoServicio(new PedidoRepositorioEnMemoria());
    }

    private Pedido pedido(String nombre, String tel) {
        return new Pedido(nombre, tel, "cliente@correo.com", TipoLente.MONOFOCAL, "Dr. Perez", null, Estado.EN_PROCESO);
    }

    @Test
    public void registrarAsignaIdYEstadoEnProceso() throws ServicioException {
        int id = servicio.registrar(pedido("Ana Gomez", "3001234567"));
        assertEquals(Estado.EN_PROCESO, servicio.buscar(id).get().getEstado());
    }

    @Test
    public void cambiarEstadoSigueElFlujoCompleto() throws ServicioException {
        int id = servicio.registrar(pedido("Ana Gomez", "3001234567"));
        assertTrue(servicio.cambiarEstado(id, Estado.LISTO));
        assertTrue(servicio.cambiarEstado(id, Estado.ENTREGADO));
        assertEquals(Estado.ENTREGADO, servicio.buscar(id).get().getEstado());
    }

    @Test(expected = ServicioException.class)
    public void noSePuedeRetrocederDeListoAEnProceso() throws ServicioException {
        int id = servicio.registrar(pedido("Ana Gomez", "3001234567"));
        servicio.cambiarEstado(id, Estado.LISTO);
        servicio.cambiarEstado(id, Estado.EN_PROCESO);
    }

    @Test(expected = ServicioException.class)
    public void cambiarEstadoDePedidoInexistenteFalla() throws ServicioException {
        servicio.cambiarEstado(999, Estado.LISTO);
    }

    @Test
    public void listarPorEstadoYContarCoinciden() throws ServicioException {
        int a = servicio.registrar(pedido("Ana", "3001234567"));
        servicio.registrar(pedido("Luis", "3007654321"));
        servicio.cambiarEstado(a, Estado.LISTO);
        assertEquals(1, servicio.listarPorEstado(Estado.LISTO).size());
        assertEquals(1, servicio.contar(Estado.LISTO));
        assertEquals(1, servicio.contar(Estado.EN_PROCESO));
        assertEquals(2, servicio.listar().size());
    }

    @Test
    public void actualizarCambiaLosDatosDelCliente() throws ServicioException {
        int id = servicio.registrar(pedido("Ana", "3001234567"));
        Pedido p = servicio.buscar(id).get();
        p.setMedicoTratante("Dra. Gomez");
        assertTrue(servicio.actualizar(p));
        assertEquals("Dra. Gomez", servicio.buscar(id).get().getMedicoTratante());
    }

    @Test
    public void eliminarQuitaElPedido() throws ServicioException {
        int id = servicio.registrar(pedido("Ana", "3001234567"));
        assertTrue(servicio.eliminar(id));
        assertFalse(servicio.buscar(id).isPresent());
    }

    // ─────────── Validaciones de datos ───────────

    @Test(expected = ServicioException.class)
    public void telefonoConLetrasSeRechaza() throws ServicioException {
        servicio.registrar(pedido("Ana", "abc12345"));
    }

    @Test(expected = ServicioException.class)
    public void telefonoMuyCortoSeRechaza() throws ServicioException {
        servicio.registrar(pedido("Ana", "123"));
    }

    @Test
    public void telefonoConFormatoInternacionalSeAcepta() throws ServicioException {
        assertTrue(servicio.registrar(pedido("Ana", "+57 (310) 456-7890")) > 0);
    }

    @Test(expected = ServicioException.class)
    public void correoSinDominioSeRechaza() throws ServicioException {
        Pedido p = pedido("Ana", "3001234567");
        p.setClienteCorreo("ana@");
        servicio.registrar(p);
    }

    @Test(expected = ServicioException.class)
    public void nombreMuyLargoSeRechaza() throws ServicioException {
        servicio.registrar(pedido(new String(new char[101]).replace('\0', 'a'), "3001234567"));
    }

    @Test
    public void correoVacioSeAcepta() throws ServicioException {
        Pedido p = pedido("Ana", "3001234567");
        p.setClienteCorreo("");
        assertTrue(servicio.registrar(p) > 0);
    }
}
