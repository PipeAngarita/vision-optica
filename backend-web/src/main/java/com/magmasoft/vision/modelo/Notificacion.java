package com.magmasoft.vision.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entidad de dominio que representa una notificacion enviada a un cliente.
 * Puede estar asociada a un pedido (relacion opcional).
 * Capa: Modelo.
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class Notificacion implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Canal por el que se envia el mensaje. */
    public enum Canal { EMAIL, SMS }
    /** Motivo de la notificacion. */
    public enum Tipo { LENTE_LISTO, RECORDATORIO, PROMOCION, NUEVO_MODELO }

    private int id;
    private Integer pedidoId;          // null si la notificacion no proviene de un pedido
    private String clienteNombre;
    private String clienteContacto;
    private Canal canal;
    private Tipo tipo;
    private String asunto;
    private String mensaje;
    private LocalDateTime fechaEnvio;

    public Notificacion() {
        this.canal = Canal.EMAIL;
    }

    public Notificacion(Integer pedidoId, String clienteNombre, String clienteContacto,
                        Canal canal, Tipo tipo, String asunto, String mensaje) {
        this.pedidoId = pedidoId;
        this.clienteNombre = clienteNombre;
        this.clienteContacto = clienteContacto;
        this.canal = canal;
        this.tipo = tipo;
        this.asunto = asunto;
        this.mensaje = mensaje;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getPedidoId() { return pedidoId; }
    public void setPedidoId(Integer pedidoId) { this.pedidoId = pedidoId; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteContacto() { return clienteContacto; }
    public void setClienteContacto(String clienteContacto) { this.clienteContacto = clienteContacto; }

    public Canal getCanal() { return canal; }
    public void setCanal(Canal canal) { this.canal = canal; }

    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }

    public String getAsunto() { return asunto; }
    public void setAsunto(String asunto) { this.asunto = asunto; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDateTime fechaEnvio) { this.fechaEnvio = fechaEnvio; }

    /** Fecha formateada para presentacion en la vista. */
    public String getFechaEnvioFormateada() {
        return fechaEnvio != null ? fechaEnvio.format(FORMATO) : "";
    }

    @Override
    public String toString() {
        return "Notificacion{id=" + id + ", pedidoId=" + pedidoId + ", cliente='" + clienteNombre
                + "', canal=" + canal + ", tipo=" + tipo + '}';
    }
}
