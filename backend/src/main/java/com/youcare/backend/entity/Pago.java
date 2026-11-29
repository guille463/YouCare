package com.youcare.backend.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.youcare.backend.config.Config;
import com.youcare.backend.entity.enums.EstadoPago;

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
}
