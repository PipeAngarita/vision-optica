package com.magmasoft.vision.servicio;

import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.persistencia.PedidoDAO;
import com.magmasoft.vision.persistencia.PedidoRepositorio;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Servicio del modulo de Pedidos.
 *
 * Contiene las reglas de negocio y validaciones previas a la persistencia.
 * La capa web nunca invoca directamente al DAO: siempre pasa por este servicio.
 *
 * Capa: Servicio (negocio).
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class PedidoServicio {

    private static final Logger LOG = Logger.getLogger(PedidoServicio.class.getName());
    private static final Pattern TELEFONO = Pattern.compile("^[0-9+()\\-\\s]{7,20}$");
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MAX_TEXTO = 100;

    private final PedidoRepositorio pedidoDAO;

    /** Constructor por defecto: usa la implementacion JDBC estandar. */
    public PedidoServicio() {
        this(new PedidoDAO());
    }

    /**
     * Constructor con inyeccion de dependencia, util para las pruebas unitarias
     * (permite sustituir el DAO por una implementacion simulada).
     */
    public PedidoServicio(PedidoRepositorio pedidoDAO) {
        this.pedidoDAO = pedidoDAO;
    }

    /**
     * Registra un nuevo pedido tras validar sus datos.
     *
     * @return identificador generado
     * @throws ServicioException si alguna regla de negocio no se cumple
     */
    public int registrar(Pedido pedido) throws ServicioException {
        validar(pedido);
        try {
            int id = pedidoDAO.insertar(pedido);
            LOG.info(() -> "Pedido registrado: id=" + id);
            return id;
        } catch (SQLException e) {
            throw new ServicioException("No fue posible registrar el pedido.", e);
        }
    }

    /** Lista todos los pedidos registrados. */
    public List<Pedido> listar() throws ServicioException {
        try {
            return pedidoDAO.listarTodos();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar los pedidos.", e);
        }
    }

    /** Lista los pedidos que se encuentran en un estado determinado. */
    public List<Pedido> listarPorEstado(Pedido.Estado estado) throws ServicioException {
        try {
            return pedidoDAO.buscarPorEstado(estado);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible filtrar los pedidos.", e);
        }
    }

    /** Busca un pedido por su identificador. */
    public Optional<Pedido> buscar(int id) throws ServicioException {
        try {
            return pedidoDAO.buscarPorId(id);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar el pedido.", e);
        }
    }

    /** Actualiza los datos de un pedido existente. */
    public boolean actualizar(Pedido pedido) throws ServicioException {
        if (pedido.getId() <= 0) {
            throw new ServicioException("El pedido debe tener un identificador válido.");
        }
        validar(pedido);
        try {
            return pedidoDAO.actualizar(pedido);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible actualizar el pedido.", e);
        }
    }

    /**
     * Cambia el estado de un pedido respetando el flujo definido:
     * EN_PROCESO → LISTO → ENTREGADO. No se permite retroceder de estado.
     */
    public boolean cambiarEstado(int id, Pedido.Estado nuevoEstado) throws ServicioException {
        Pedido pedido = buscar(id).orElseThrow(
                () -> new ServicioException("El pedido " + id + " no existe."));

        if (!esTransicionValida(pedido.getEstado(), nuevoEstado)) {
            throw new ServicioException("No se puede pasar de " + pedido.getEstado()
                    + " a " + nuevoEstado + ".");
        }
        Pedido.Estado anterior = pedido.getEstado();
        pedido.setEstado(nuevoEstado);
        boolean ok = actualizar(pedido);
        LOG.info(() -> "Pedido " + id + ": " + anterior + " -> " + nuevoEstado);
        return ok;
    }

    /** Elimina un pedido por su identificador. */
    public boolean eliminar(int id) throws ServicioException {
        try {
            return pedidoDAO.eliminar(id);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible eliminar el pedido.", e);
        }
    }

    /** Cuenta los pedidos en un estado dado (indicadores del dashboard). */
    public int contar(Pedido.Estado estado) throws ServicioException {
        try {
            return pedidoDAO.contarPorEstado(estado);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible obtener los indicadores.", e);
        }
    }

    /**
     * Valida que la transicion de estado sea permitida.
     * Regla: el estado solo puede avanzar, nunca retroceder.
     */
    public boolean esTransicionValida(Pedido.Estado actual, Pedido.Estado nuevo) {
        if (actual == nuevo) {
            return true;
        }
        switch (actual) {
            case EN_PROCESO: return nuevo == Pedido.Estado.LISTO || nuevo == Pedido.Estado.ENTREGADO;
            case LISTO:      return nuevo == Pedido.Estado.ENTREGADO;
            case ENTREGADO:  return false;
            default:         return false;
        }
    }

    /** Validaciones de datos obligatorios y coherencia. */
    private void validar(Pedido pedido) throws ServicioException {
        if (pedido == null) {
            throw new ServicioException("El pedido no puede ser nulo.");
        }
        if (esVacio(pedido.getClienteNombre())) {
            throw new ServicioException("El nombre del cliente es obligatorio.");
        }
        if (esVacio(pedido.getClienteTelefono())) {
            throw new ServicioException("El teléfono del cliente es obligatorio.");
        }
        if (pedido.getClienteNombre().trim().length() > MAX_TEXTO) {
            throw new ServicioException("El nombre del cliente no puede superar " + MAX_TEXTO + " caracteres.");
        }
        if (!TELEFONO.matcher(pedido.getClienteTelefono().trim()).matches()) {
            throw new ServicioException("El teléfono solo admite números, espacios, + y guiones (7 a 20 caracteres).");
        }
        if (pedido.getMedicoTratante() != null && pedido.getMedicoTratante().trim().length() > MAX_TEXTO) {
            throw new ServicioException("El nombre del médico no puede superar " + MAX_TEXTO + " caracteres.");
        }
        if (pedido.getClienteCorreo() != null && !pedido.getClienteCorreo().isEmpty()
                && !CORREO.matcher(pedido.getClienteCorreo().trim()).matches()) {
            throw new ServicioException("El correo electrónico no tiene un formato válido.");
        }
        if (pedido.getTipoLente() == null) {
            throw new ServicioException("Debe seleccionar el tipo de lente.");
        }
        if (pedido.getFechaEstimada() != null
                && pedido.getFechaEstimada().isBefore(LocalDate.now().minusYears(1))) {
            throw new ServicioException("La fecha estimada no es coherente.");
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
