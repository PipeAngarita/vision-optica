package com.magmasoft.vision.persistencia;

import com.magmasoft.vision.modelo.Usuario;
import com.magmasoft.vision.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC del acceso a datos de la entidad Usuario.
 * Soporta la autenticacion del modulo de Seguridad.
 *
 * Capa: Persistencia. Patron: DAO.
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class UsuarioDAO implements GenericoDAO<Usuario> {

    private static final String SQL_INSERTAR =
            "INSERT INTO usuario (usuario, clave_hash, salt, nombre_completo, rol, activo) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR =
            "SELECT * FROM usuario ORDER BY usuario";

    private static final String SQL_BUSCAR_ID =
            "SELECT * FROM usuario WHERE id = ?";

    private static final String SQL_BUSCAR_NOMBRE =
            "SELECT * FROM usuario WHERE usuario = ? AND activo = TRUE";

    private static final String SQL_ACTUALIZAR =
            "UPDATE usuario SET nombre_completo = ?, rol = ?, activo = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM usuario WHERE id = ?";

    @Override
    public int insertar(Usuario u) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getUsuario());
            ps.setString(2, u.getClaveHash());
            ps.setString(3, u.getSalt());
            ps.setString(4, u.getNombreCompleto());
            ps.setString(5, u.getRol().name());
            ps.setBoolean(6, u.isActivo());

            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    u.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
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
    public Optional<Usuario> buscarPorId(int id) throws SQLException {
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

    /** Busca un usuario activo por su nombre de usuario (usado en el login). */
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_NOMBRE)) {

            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean actualizar(Usuario u) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_ACTUALIZAR)) {

            ps.setString(1, u.getNombreCompleto());
            ps.setString(2, u.getRol().name());
            ps.setBoolean(3, u.isActivo());
            ps.setInt(4, u.getId());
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

    /** Convierte la fila actual del ResultSet en un objeto Usuario. */
    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setUsuario(rs.getString("usuario"));
        u.setClaveHash(rs.getString("clave_hash"));
        u.setSalt(rs.getString("salt"));
        u.setNombreCompleto(rs.getString("nombre_completo"));
        u.setRol(Usuario.Rol.valueOf(rs.getString("rol")));
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }
}
