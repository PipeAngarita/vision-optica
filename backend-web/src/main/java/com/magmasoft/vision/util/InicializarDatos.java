package com.magmasoft.vision.util;

import com.magmasoft.vision.modelo.Usuario;
import com.magmasoft.vision.servicio.AutenticacionServicio;
import com.magmasoft.vision.servicio.ServicioException;

import java.util.logging.Logger;

/**
 * Utilitario de inicializacion del ambiente.
 *
 * Crea los usuarios base del sistema con sus claves ya cifradas.
 * Se ejecuta una sola vez al preparar un ambiente nuevo:
 *
 *   java -cp ... com.magmasoft.vision.util.InicializarDatos
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class InicializarDatos {

    private static final Logger LOG = Logger.getLogger(InicializarDatos.class.getName());

    /**
     * Crea los usuarios iniciales. Las claves se leen de las variables de entorno
     * VISION_ADMIN_CLAVE y VISION_EMPLEADO_CLAVE; si falta alguna, ese usuario se omite.
     */
    public static void main(String[] args) {
        ejecutar();
    }

    /** Crea los usuarios iniciales que falten; se invoca tambien al arrancar la aplicacion. */
    public static void ejecutar() {
        AutenticacionServicio servicio = new AutenticacionServicio();

        crear(servicio, "admin", System.getenv("VISION_ADMIN_CLAVE"),
                "Administrador VISION", Usuario.Rol.ADMINISTRADOR);
        crear(servicio, "empleado", System.getenv("VISION_EMPLEADO_CLAVE"),
                "Empleado Mostrador", Usuario.Rol.EMPLEADO);

        LOG.info("Inicializacion finalizada.");
    }

    private static void crear(AutenticacionServicio servicio, String usuario,
                              String clave, String nombre, Usuario.Rol rol) {
        if (clave == null || clave.isEmpty()) {
            LOG.warning("Omitido '" + usuario + "': falta su variable de entorno de clave.");
            return;
        }
        try {
            int id = servicio.registrar(usuario, clave, nombre, rol);
            LOG.info("Usuario creado: " + usuario + " (id=" + id + ", rol=" + rol + ")");
        } catch (ServicioException e) {
            LOG.warning("Omitido '" + usuario + "': " + e.getMessage());
        }
    }
}
