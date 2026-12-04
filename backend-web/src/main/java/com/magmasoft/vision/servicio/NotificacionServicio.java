package com.magmasoft.vision.servicio;

import com.magmasoft.vision.modelo.Notificacion;
import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.persistencia.NotificacionDAO;
import com.magmasoft.vision.persistencia.NotificacionRepositorio;

import java.sql.SQLException;
import java.util.List;

/**
 * Servicio del modulo de Notificaciones.
 *
 * Punto de integracion entre modulos: este servicio colabora con
 * PedidoServicio para generar automaticamente la notificacion de
 * "lente listo" a partir de un pedido existente, reutilizando sus datos
 * de cliente y validando su estado antes de enviar.
 *
 * Capa: Servicio (negocio).
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class NotificacionServicio {

    private final NotificacionRepositorio notificacionDAO;
    private final PedidoServicio pedidoServicio;

    public NotificacionServicio() {
        this(new NotificacionDAO(), new PedidoServicio());
    }

    /** Constructor con inyeccion de dependencias (facilita las pruebas unitarias). */
    public NotificacionServicio(NotificacionRepositorio notificacionDAO, PedidoServicio pedidoServicio) {
        this.notificacionDAO = notificacionDAO;
        this.pedidoServicio = pedidoServicio;
    }

    /** Registra el envio de una notificacion despues de validarla. */
    public int enviar(Notificacion notificacion) throws ServicioException {
        validar(notificacion);
        try {
            return notificacionDAO.insertar(notificacion);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible registrar la notificación.", e);
        }
    }

    /**
     * INTEGRACION ENTRE MODULOS — Genera y envia la notificacion de "lente listo"
     * a partir de un pedido.
     *
     * Toma los datos del cliente desde el modulo de Pedidos, valida que el
     * pedido efectivamente este en estado LISTO, arma el mensaje con la
     * plantilla correspondiente y lo registra en el modulo de Notificaciones,
     * dejando la trazabilidad mediante la relacion pedido_id.
     *
     * @param pedidoId identificador del pedido que origina la notificacion
     * @param canal    canal por el que se enviara (EMAIL o SMS)
     * @return identificador de la notificacion generada
     */
    public int notificarPedidoListo(int pedidoId, Notificacion.Canal canal) throws ServicioException {
        Pedido pedido = pedidoServicio.buscar(pedidoId).orElseThrow(
                () -> new ServicioException("El pedido " + pedidoId + " no existe."));

        if (!pedido.puedeNotificarse()) {
            throw new ServicioException("Solo se puede notificar un pedido en estado LISTO. "
                    + "El pedido " + pedidoId + " está en estado " + pedido.getEstado() + ".");
        }

        // El contacto depende del canal seleccionado
        String contacto = (canal == Notificacion.Canal.EMAIL)
                ? pedido.getClienteCorreo()
                : pedido.getClienteTelefono();

        if (contacto == null || contacto.trim().isEmpty()) {
            throw new ServicioException("El cliente no tiene un contacto registrado para el canal " + canal + ".");
        }

        Notificacion notificacion = new Notificacion(
                pedidoId,
                pedido.getClienteNombre(),
                contacto,
                canal,
                Notificacion.Tipo.LENTE_LISTO,
                "Su lente ya está listo para retirar - VISION Óptica",
                construirMensaje(pedido)
        );

        return enviar(notificacion);
    }

    /** Lista el historial completo de notificaciones. */
    public List<Notificacion> listar() throws ServicioException {
        try {
            return notificacionDAO.listarTodos();
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar el historial.", e);
        }
    }

    /** Filtra el historial por canal de envio. */
    public List<Notificacion> listarPorCanal(Notificacion.Canal canal) throws ServicioException {
        try {
            return notificacionDAO.buscarPorCanal(canal);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible filtrar el historial.", e);
        }
    }

    /** Recupera las notificaciones asociadas a un pedido (trazabilidad). */
    public List<Notificacion> listarPorPedido(int pedidoId) throws ServicioException {
        try {
            return notificacionDAO.buscarPorPedido(pedidoId);
        } catch (SQLException e) {
            throw new ServicioException("No fue posible consultar las notificaciones del pedido.", e);
        }
    }

    /** Construye el cuerpo del mensaje usando los datos reales del pedido. */
    public String construirMensaje(Pedido pedido) {
        return "Estimado(a) " + pedido.getClienteNombre() + ",\n\n"
                + "Le informamos que su pedido de lentes tipo "
                + pedido.getTipoLente().name().toLowerCase()
                + " ya se encuentra listo para ser retirado en nuestra óptica.\n\n"
                + "Horario de atención: lunes a sábado, 8:00 a.m. a 6:00 p.m.\n\n"
                + "Gracias por confiar en VISION Óptica.";
    }

    /** Validaciones de datos obligatorios de la notificacion. */
    private void validar(Notificacion n) throws ServicioException {
        if (n == null) {
            throw new ServicioException("La notificación no puede ser nula.");
        }
        if (esVacio(n.getClienteNombre())) {
            throw new ServicioException("El nombre del cliente es obligatorio.");
        }
        if (esVacio(n.getClienteContacto())) {
            throw new ServicioException("El contacto del cliente es obligatorio.");
        }
        if (n.getCanal() == Notificacion.Canal.EMAIL && !n.getClienteContacto().contains("@")) {
            throw new ServicioException("Para el canal EMAIL el contacto debe ser un correo válido.");
        }
        if (esVacio(n.getMensaje())) {
            throw new ServicioException("El mensaje no puede estar vacio.");
        }
        if (n.getTipo() == null) {
            throw new ServicioException("Debe indicar el tipo de notificación.");
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
