package com.magmasoft.vision.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad de dominio que representa un pedido de lentes.
 * Capa: Modelo.
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Tipo de lente que solicita el cliente. */
    public enum TipoLente { MONOFOCAL, BIFOCAL, PROGRESIVO }
    /** Estado del pedido; solo avanza: EN_PROCESO, LISTO, ENTREGADO. */
    public enum Estado { EN_PROCESO, LISTO, ENTREGADO }

    private int id;
    private String clienteNombre;
    private String clienteTelefono;
    private String clienteCorreo;
    private TipoLente tipoLente;
    private String medicoTratante;
    private LocalDate fechaEstimada;
    private Estado estado;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaActualizacion;

    public Pedido() {
        this.tipoLente = TipoLente.MONOFOCAL;
        this.estado = Estado.EN_PROCESO;
    }

    public Pedido(String clienteNombre, String clienteTelefono, String clienteCorreo,
                  TipoLente tipoLente, String medicoTratante, LocalDate fechaEstimada, Estado estado) {
        this.clienteNombre = clienteNombre;
        this.clienteTelefono = clienteTelefono;
        this.clienteCorreo = clienteCorreo;
        this.tipoLente = tipoLente;
        this.medicoTratante = medicoTratante;
        this.fechaEstimada = fechaEstimada;
        this.estado = estado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }

    public String getClienteCorreo() { return clienteCorreo; }
    public void setClienteCorreo(String clienteCorreo) { this.clienteCorreo = clienteCorreo; }

    public TipoLente getTipoLente() { return tipoLente; }
    public void setTipoLente(TipoLente tipoLente) { this.tipoLente = tipoLente; }

    public String getMedicoTratante() { return medicoTratante; }
    public void setMedicoTratante(String medicoTratante) { this.medicoTratante = medicoTratante; }

    public LocalDate getFechaEstimada() { return fechaEstimada; }
    public void setFechaEstimada(LocalDate fechaEstimada) { this.fechaEstimada = fechaEstimada; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    /** Regla de negocio: un pedido listo puede notificarse al cliente. */
    public boolean puedeNotificarse() {
        return estado == Estado.LISTO;
    }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", cliente='" + clienteNombre + "', tipoLente=" + tipoLente
                + ", estado=" + estado + ", fechaEstimada=" + fechaEstimada + '}';
    }
}
