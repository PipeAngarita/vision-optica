package com.magmasoft.vision.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestor de conexiones a la base de datos.
 *
 * Patron de diseño aplicado: Singleton. Una unica instancia carga la
 * configuracion desde database.properties y la clave desde la variable de
 * entorno VISION_DB_CLAVE, sin credenciales en el repositorio.
 *
 * Capa: Utilidades / infraestructura de persistencia.
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIG = "database.properties";

    private static ConexionBD instancia;

    private final String url;
    private final String usuario;
    private final String clave;

    /** Constructor privado: la instancia se obtiene con getInstancia(). */
    private ConexionBD() {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIG)) {
            if (in == null) {
                throw new IllegalStateException("No se encontro el archivo " + ARCHIVO_CONFIG);
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer " + ARCHIVO_CONFIG, e);
        }

        this.url = valor("VISION_DB_URL", props.getProperty("db.url"));
        this.usuario = valor("VISION_DB_USUARIO", props.getProperty("db.usuario"));
        this.clave = System.getenv("VISION_DB_CLAVE");
        if (this.clave == null) {
            throw new IllegalStateException("Falta la variable de entorno VISION_DB_CLAVE");
        }

        try {
            Class.forName(props.getProperty("db.driver"));
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver JDBC no encontrado", e);
        }
    }

    /** Devuelve la variable de entorno si existe; si no, el valor del archivo. */
    private static String valor(String variable, String porDefecto) {
        String v = System.getenv(variable);
        return (v == null || v.isEmpty()) ? porDefecto : v;
    }

    /** Retorna la instancia unica del gestor (inicializacion perezosa y sincronizada). */
    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /** Abre una nueva conexion a la base de datos. */
    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    /** Atajo estatico equivalente a getInstancia().obtenerConexion(). */
    public static Connection abrir() throws SQLException {
        return getInstancia().obtenerConexion();
    }
}
