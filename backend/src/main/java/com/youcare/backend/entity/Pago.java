package com.youcare.backend.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.youcare.backend.config.Config;
import com.youcare.backend.entity.enums.EstadoPago;
import com.youcare.backend.exception.ValidacionException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Pago de una {@link Reserva}. Se cobra al cliente el importe completo y
 * se queda con una comisión para YouCare. El resto es para el proveedor.
 * <p>
 * Una reserva puede tener varios pagos (un intento fallido y
 * otro correcto después). Inicia en {@code PENDIENTE} y cambia de estado con
 * {@link #completar(String)}, {@link #marcarComoFallido()} y
 * {@link #reembolsar()}.
 * </p>
 */
@Entity
@Table(name = "pago")
public class Pago {

    /** PK */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Un pago solo tiene 1 reserva. 1 reserva puede tener varios pagos */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reserva_id", nullable = false, updatable = false)
    private Reserva reserva;

    /** Total cobrado al cliente. */
    @Column(nullable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    /** Parte del importe que se queda YouCare. */
    @Column(nullable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal comision;

    /** Estado del pago */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = Config.MAX_LONGITUD_ESTADO)
    private EstadoPago estado;

    /** Id de la operación en la pasarela de pago */
    @Column(name = "referencia_externa", length = Config.MAX_LONGITUD_REFERENCIA_PAGO)
    private String idReferenciaPago;

    /** {@code null} mientras la pasarela no confirme el pago. */
    @Column(name = "fecha_pago")
    private Instant fechaPago;

    /** Fecha de creación del pago */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    // ========== CONSTRUCTORES ===========

    /** Requerido por JPA */
    protected Pago() {
    }

    /**
     * Crea un pago pendiente.
     *
     * @param reserva  reserva que se paga
     * @param importe  importe total cobrado al cliente (> 0)
     * @param comision parte del importe que se queda YouCare (entre 0 y el importe)
     * @throws ValidacionException si falta la reserva o los importes no son válidos
     */
    public Pago(Reserva reserva, BigDecimal importe, BigDecimal comision) {
        // Reserva no debe ser null
        if (reserva == null) {
            throw new ValidacionException("reserva", "La reserva es obligatoria");
        }
        // importe no debe ser null. Ha de ser > a 0
        if (importe == null || importe.signum() <= 0) {
            throw new ValidacionException("importe", "El importe debe ser mayor que 0");
        }
        // La comisión no debe ser null y tampoco <= 0
        if (comision == null || comision.signum() < 0 || comision.compareTo(importe) > 0) {
            throw new ValidacionException("comision", "La comisión debe estar entre 0 y el importe");
        }
        this.reserva = reserva;
        this.importe = importe;
        this.comision = comision;
        this.estado = EstadoPago.PENDIENTE;
    }

    // =========== GETTERS & SETTERS =========== //

    public Long getId() {
        return id;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public BigDecimal getComision() {
        return comision;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    /**
     * 
     * @return referencia de la pasarela, o {@code null} si aún no se ha completado
     */
    public String getIdReferenciaPago() {
        return idReferenciaPago;
    }

    /**
     * 
     * @return fecha de confirmación (confirmación), o {@code null} si aún no se ha
     *         completado
     */
    public Instant getFechaPago() {
        return fechaPago;
    }

    /**
     * 
     * @return fecha en la que se creo el pago
     */
    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    // =========== MÉTODOS =========== //
    /**
     * Se adjudica una fecha de creación al crearse el pago
     */
    @PrePersist
    private void alCrear() {
        this.fechaCreacion = Instant.now();
    }

    /** @return lo que recibe el proveedor: el importe menos la comisión */
    public BigDecimal getImporteProveedor() {
        // Al ser bigdecimal no se pued restar importe - comision. Se hace por medio de
        // substract() que hace eso mismo pero par alos bigdecimal
        return importe.subtract(comision);
    }

    /**
     * Valida el estado del pago si se quiere pasar al nuevo. Comprueba pues que no
     * se pueda pasara de un estado a otro que no corresponde
     * 
     * @param nuevo     nuevo estado al que se pretende cambiar
     * @param requerido estado necesario para poder pasar al nuevo
     * 
     * @throws ValidacinoException lanza excepción si el estado no puede pasar al
     *                             nuevo
     */
    private void validarEstado(EstadoPago nuevo, EstadoPago requerido) {
        if (estado != requerido) {
            throw new ValidacionException("estado",
                    "No se puede pasar un pago de " + estado + " a " + nuevo);
        }
    }

    /**
     * La pasarela confirma el pago y pasa de {@code PENDIENTE} a
     * {@code COMPLETADO}.
     *
     * @param idReferenciaPago identificador de la operación en la pasarela
     * @throws ValidacionException si no está pendiente o la referencia no es válida
     */
    public void completar(String idReferenciaPago) {
        validarEstado(EstadoPago.COMPLETADO, EstadoPago.PENDIENTE);
        // No debe ser null ni estar vacía
        if (idReferenciaPago == null || idReferenciaPago.isBlank()) {
            throw new ValidacionException("idReferenciaPago", "La referencia de la pasarela es obligatoria");
        }
        // Debe ser menor al limite indicado en config
        if (idReferenciaPago.strip().length() > Config.MAX_LONGITUD_REFERENCIA_PAGO) {
            throw new ValidacionException("referenciaExterna",
                    "La referencia no puede superar " + Config.MAX_LONGITUD_REFERENCIA_PAGO + " caracteres");
        }
        this.idReferenciaPago = idReferenciaPago.strip();
        this.fechaPago = Instant.now(); // Confirmación del pago
        this.estado = EstadoPago.COMPLETADO;
    }

    /**
     * 
     * La pasarela lo rechaza. Pasa de {@code PENDIENTE} a {@code FALLIDO}.
     */
    public void marcarComoFallido() {
        validarEstado(EstadoPago.FALLIDO, EstadoPago.PENDIENTE);
        this.estado = EstadoPago.FALLIDO;
    }

    /**
     * 
     * Se devuelve el dinero al cliente. Pasa de {@code COMPLETADO} a
     * {@code REEMBOLSADO}.
     */
    public void reembolsar() {
        validarEstado(EstadoPago.REEMBOLSADO, EstadoPago.COMPLETADO);
        this.estado = EstadoPago.REEMBOLSADO;
    }

}
