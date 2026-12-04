package com.magmasoft.vision.persistencia;

import com.magmasoft.vision.modelo.Notificacion;
import com.magmasoft.vision.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC del acceso a datos de la entidad Notificacion.
 *
 * Capa: Persistencia. Patron: DAO.
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class NotificacionDAO implements NotificacionRepositorio {

    private static final String SQL_INSERTAR =
            "INSERT INTO notificacion (pedido_id, cliente_nombre, cliente_contacto, canal, tipo, asunto, mensaje) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR =
            "SELECT * FROM notificacion ORDER BY fecha_envio DESC";

    private static final String SQL_BUSCAR_ID =
            "SELECT * FROM notificacion WHERE id = ?";

    private static final String SQL_BUSCAR_CANAL =
            "SELECT * FROM notificacion WHERE canal = ? ORDER BY fecha_envio DESC";

    private static final String SQL_BUSCAR_PEDIDO =
            "SELECT * FROM notificacion WHERE pedido_id = ? ORDER BY fecha_envio DESC";

    private static final String SQL_ACTUALIZAR =
            "UPDATE notificacion SET cliente_nombre = ?, cliente_contacto = ?, canal = ?, "
            + "tipo = ?, asunto = ?, mensaje = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM notificacion WHERE id = ?";

    @Override
    public int insertar(Notificacion n) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            if (n.getPedidoId() != null) {
                ps.setInt(1, n.getPedidoId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, n.getClienteNombre());
            ps.setString(3, n.getClienteContacto());
            ps.setString(4, n.getCanal().name());
            ps.setString(5, n.getTipo().name());
            ps.setString(6, n.getAsunto());
            ps.setString(7, n.getMensaje());

            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    n.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public List<Notificacion> listarTodos() throws SQLException {
        List<Notificacion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Optional<Notificacion> buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    /** Filtra el historial por canal de envio (EMAIL o SMS). */
    public List<Notificacion> buscarPorCanal(Notificacion.Canal canal) throws SQLException {
        List<Notificacion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_CANAL)) {

            ps.setString(1, canal.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Recupera las notificaciones generadas a partir de un pedido (integracion entre modulos). */
    public List<Notificacion> buscarPorPedido(int pedidoId) throws SQLException {
        List<Notificacion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_PEDIDO)) {

            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public boolean actualizar(Notificacion n) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_ACTUALIZAR)) {

            ps.setString(1, n.getClienteNombre());
            ps.setString(2, n.getClienteContacto());
            ps.setString(3, n.getCanal().name());
            ps.setString(4, n.getTipo().name());
            ps.setString(5, n.getAsunto());
            ps.setString(6, n.getMensaje());
            ps.setInt(7, n.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Notificacion. */
    private Notificacion mapear(ResultSet rs) throws SQLException {
        Notificacion n = new Notificacion();
        n.setId(rs.getInt("id"));

        int pedidoId = rs.getInt("pedido_id");
        n.setPedidoId(rs.wasNull() ? null : pedidoId);

        n.setClienteNombre(rs.getString("cliente_nombre"));
        n.setClienteContacto(rs.getString("cliente_contacto"));
        n.setCanal(Notificacion.Canal.valueOf(rs.getString("canal")));
        n.setTipo(Notificacion.Tipo.valueOf(rs.getString("tipo")));
        n.setAsunto(rs.getString("asunto"));
        n.setMensaje(rs.getString("mensaje"));

        Timestamp envio = rs.getTimestamp("fecha_envio");
        if (envio != null) {
            n.setFechaEnvio(envio.toLocalDateTime());
        }
        return n;
    }
}
