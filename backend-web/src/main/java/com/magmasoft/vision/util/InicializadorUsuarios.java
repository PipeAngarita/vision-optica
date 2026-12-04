package com.magmasoft.vision.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Crea los usuarios iniciales al arrancar la aplicacion, si estan definidas las
 * variables de entorno VISION_ADMIN_CLAVE y VISION_EMPLEADO_CLAVE.
 * Si la base de datos aun no responde, la aplicacion arranca igual y lo registra.
 */
@WebListener
public class InicializadorUsuarios implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(InicializadorUsuarios.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        try {
            InicializarDatos.ejecutar();
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "No se pudieron crear los usuarios iniciales: {0}", e.getMessage());
        }
    }
}
