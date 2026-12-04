package com.magmasoft.vision.persistencia;

import com.magmasoft.vision.modelo.Pedido;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos de los pedidos.
 *
 * La capa de servicio depende de esta interfaz y no de JDBC, lo que permite
 * probar las reglas de negocio con una implementacion en memoria.
 */
public interface PedidoRepositorio extends GenericoDAO<Pedido> {

    /** Lista los pedidos que estan en el estado indicado. */
    List<Pedido> buscarPorEstado(Pedido.Estado estado) throws SQLException;

    /** Cuenta los pedidos que estan en el estado indicado. */
    int contarPorEstado(Pedido.Estado estado) throws SQLException;
}
