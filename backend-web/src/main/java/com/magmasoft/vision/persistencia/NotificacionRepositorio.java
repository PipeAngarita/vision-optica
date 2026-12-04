package com.magmasoft.vision.persistencia;

import com.magmasoft.vision.modelo.Notificacion;

import java.sql.SQLException;
import java.util.List;

/** Contrato de acceso a datos de las notificaciones. */
public interface NotificacionRepositorio extends GenericoDAO<Notificacion> {

    /** Lista las notificaciones enviadas por un canal. */
    List<Notificacion> buscarPorCanal(Notificacion.Canal canal) throws SQLException;

    /** Lista las notificaciones asociadas a un pedido. */
    List<Notificacion> buscarPorPedido(int pedidoId) throws SQLException;
}
