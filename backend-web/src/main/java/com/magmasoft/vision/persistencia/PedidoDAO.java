package com.magmasoft.vision.persistencia;

import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC del acceso a datos de la entidad Pedido.
 *
 * Todas las sentencias usan PreparedStatement, lo que parametriza los valores
 * y previene inyeccion SQL (mecanismo de seguridad de la capa de persistencia).
 *
 * Capa: Persistencia. Patron: DAO.
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class PedidoDAO implements PedidoRepositorio {

    private static final String SQL_INSERTAR =
            "INSERT INTO pedido (cliente_nombre, cliente_telefono, cliente_correo, "
            + "tipo_lente, medico_tratante, fecha_estimada, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR =
            "SELECT * FROM pedido ORDER BY fecha_registro DESC";

    private static final String SQL_BUSCAR_ID =
            "SELECT * FROM pedido WHERE id = ?";

    private static final String SQL_BUSCAR_ESTADO =
            "SELECT * FROM pedido WHERE estado = ? ORDER BY fecha_registro DESC";

    private static final String SQL_ACTUALIZAR =
            "UPDATE pedido SET cliente_nombre = ?, cliente_telefono = ?, cliente_correo = ?, "
            + "tipo_lente = ?, medico_tratante = ?, fecha_estimada = ?, estado = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM pedido WHERE id = ?";

    private static final String SQL_CONTAR_ESTADO =
            "SELECT COUNT(*) FROM pedido WHERE estado = ?";

    @Override
    public int insertar(Pedido pedido) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, pedido);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    pedido.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public List<Pedido> listarTodos() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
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
    public Optional<Pedido> buscarPorId(int id) throws SQLException {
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

    /** Consulta especifica del modulo: filtra pedidos por estado. */
    public List<Pedido> buscarPorEstado(Pedido.Estado estado) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_ESTADO)) {

            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Cuenta los pedidos que se encuentran en un estado dado (usado por el dashboard). */
    public int contarPorEstado(Pedido.Estado estado) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_CONTAR_ESTADO)) {

            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean actualizar(Pedido pedido) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_ACTUALIZAR)) {

            asignarParametros(ps, pedido);
            ps.setInt(8, pedido.getId());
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

    /** Asigna los siete parametros comunes de insercion y actualizacion. */
    private void asignarParametros(PreparedStatement ps, Pedido p) throws SQLException {
        ps.setString(1, p.getClienteNombre());
        ps.setString(2, p.getClienteTelefono());
        ps.setString(3, p.getClienteCorreo());
        ps.setString(4, p.getTipoLente().name());
        ps.setString(5, p.getMedicoTratante());
        ps.setDate(6, p.getFechaEstimada() != null ? Date.valueOf(p.getFechaEstimada()) : null);
        ps.setString(7, p.getEstado().name());
    }

    /** Convierte la fila actual del ResultSet en un objeto Pedido. */
    private Pedido mapear(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setClienteNombre(rs.getString("cliente_nombre"));
        p.setClienteTelefono(rs.getString("cliente_telefono"));
        p.setClienteCorreo(rs.getString("cliente_correo"));
        p.setTipoLente(Pedido.TipoLente.valueOf(rs.getString("tipo_lente")));
        p.setMedicoTratante(rs.getString("medico_tratante"));

        Date fecha = rs.getDate("fecha_estimada");
        if (fecha != null) {
            p.setFechaEstimada(fecha.toLocalDate());
        }
        p.setEstado(Pedido.Estado.valueOf(rs.getString("estado")));

        Timestamp registro = rs.getTimestamp("fecha_registro");
        if (registro != null) {
            p.setFechaRegistro(registro.toLocalDateTime());
        }
        Timestamp actualizacion = rs.getTimestamp("fecha_actualizacion");
        if (actualizacion != null) {
            p.setFechaActualizacion(actualizacion.toLocalDateTime());
        }
        return p;
    }
}
