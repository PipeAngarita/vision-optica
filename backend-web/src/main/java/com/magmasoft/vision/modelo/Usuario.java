package com.magmasoft.vision.modelo;

import java.io.Serializable;

/**
 * Entidad de dominio que representa un usuario del sistema.
 * Capa: Modelo (entidades de negocio, sin logica ni dependencias externas).
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Roles soportados por el sistema. */
    public enum Rol { ADMINISTRADOR, EMPLEADO }

    private int id;
    private String usuario;
    private String claveHash;
    private String salt;
    private String nombreCompleto;
    private Rol rol;
    private boolean activo;

    public Usuario() {
    }

    public Usuario(String usuario, String nombreCompleto, Rol rol) {
        this.usuario = usuario;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    /** Indica si el usuario tiene privilegios administrativos. */
    public boolean esAdministrador() {
        return rol == Rol.ADMINISTRADOR;
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", usuario='" + usuario + "', rol=" + rol + ", activo=" + activo + '}';
    }
}
