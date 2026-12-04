package com.magmasoft.vision.servicio;

/**
 * Excepcion de negocio del sistema.
 *
 * Permite que la capa de servicio informe a la capa web sobre violaciones
 * de reglas de negocio o validaciones fallidas, sin exponer detalles
 * tecnicos de la base de datos al usuario final.
 *
 * Capa: Servicio (negocio).
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class ServicioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ServicioException(String mensaje) {
        super(mensaje);
    }

    public ServicioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
