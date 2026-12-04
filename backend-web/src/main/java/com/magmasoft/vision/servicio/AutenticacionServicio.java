package com.magmasoft.vision.servicio;

import com.magmasoft.vision.modelo.Usuario;
import com.magmasoft.vision.persistencia.UsuarioDAO;
import com.magmasoft.vision.seguridad.GestorClaves;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Servicio del modulo de Seguridad.
 *
 * Responsable del registro de usuarios (cifrando la clave con sal) y de la
 * autenticacion. Nunca expone ni compara claves en texto plano.
 *
 * Capa: Servicio (negocio).
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class AutenticacionServicio {

    private static final int LONGITUD_MINIMA_CLAVE = 6;

    private final UsuarioDAO usuarioDAO;

    public AutenticacionServicio() {
        this(new UsuarioDAO());
    }

    /** Constructor con inyeccion de dependencia (facilita las pruebas unitarias). */
    public AutenticacionServicio(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Registra un nuevo usuario generando su sal y el hash de la clave.
     *
     * @param nombreUsuario  identificador de acceso
     * @param claveEnClaro   contraseña en texto plano (no se almacena)
     * @param nombreCompleto nombre para mostrar
     * @param rol            rol asignado
     * @return identificador generado
     */
    public int registrar(String nombreUsuario, String claveEnClaro,
                         String nombreCompleto, Usuario.Rol rol) throws ServicioException {

        if (esVacio(nombreUsuario)) {
            throw new ServicioException("El nombre de usuario es obligatorio.");
        }
        if (claveEnClaro == null || claveEnClaro.length() < LONGITUD_MINIMA_CLAVE) {
            throw new ServicioException("La clave debe tener al menos "
                    + LONGITUD_MINIMA_CLAVE + " caracteres.");
        }
        if (esVacio(nombreCompleto)) {
            throw new ServicioException("El nombre completo es obligatorio.");
        }

        try {
            if (usuarioDAO.buscarPorNombreUsuario(nombreUsuario).isPresent()) {
                throw new ServicioException("El usuario '" + nombreUsuario + "' ya existe.");
            }

            String salt = GestorClaves.generarSalt();
            String hash = GestorClaves.calcularHash(claveEnClaro, salt);

            Usuario usuario = new Usuario(nombreUsuario, nombreCompleto, rol);
            usuario.setSalt(salt);
            usuario.setClaveHash(hash);

            return usuarioDAO.insertar(usuario);

        } catch (SQLException e) {
            throw new ServicioException("No fue posible registrar el usuario.", e);
        }
    }

    /**
     * Autentica un usuario contra las credenciales almacenadas.
     *
     * @return el usuario autenticado, o vacio si las credenciales no son validas
     */
    public Optional<Usuario> autenticar(String nombreUsuario, String claveEnClaro) throws ServicioException {
        if (esVacio(nombreUsuario) || claveEnClaro == null || claveEnClaro.isEmpty()) {
            return Optional.empty();
        }

        try {
            Optional<Usuario> encontrado = usuarioDAO.buscarPorNombreUsuario(nombreUsuario);
            if (!encontrado.isPresent()) {
                return Optional.empty();
            }

            Usuario usuario = encontrado.get();
            boolean valida = GestorClaves.verificar(claveEnClaro, usuario.getSalt(), usuario.getClaveHash());

            return valida ? Optional.of(usuario) : Optional.empty();

        } catch (SQLException e) {
            throw new ServicioException("No fue posible validar las credenciales.", e);
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
