package com.youcare.backend.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.youcare.backend.config.Config;
import com.youcare.backend.entity.enums.EstadoReserva;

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
 * Reserva de un servicio de cuidados donde un {@link Cliente} contrata a quien
 * ofrece el servicio, un {@link Cuidador} o una {@link Empresa}, para
 * <p>
 * Siempre hay exactamente un cuidador o empresa. Comienza como
 * {@code PENDIENTE} y cambia de estado con los métodos
 * {@link #confirmar()}, {@link #rechazar()}, {@link #iniciar()},
 * {@link #completar()} y {@link #cancelar()}, que solo permiten las
 * transiciones válidas.
 * </p>
 */
@Entity
@Table(name = "reserva")
public class Reserva {

    /** PK */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Cliente de la reserva (una reserva tiene un cliente, un cliente
     * puede tener muchas reservas)
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false, updatable = false)
    private Cliente cliente;

    /**
     * Se completa solo si se reserva a un cuidador en caso de empresa seria null.
     * (una reserva puede tener 0 o 1 cuidador, el cuidor puede tener muchas
     * reservas)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuidador_id", updatable = false)
    private Cuidador cuidador;

    /**
     * Se completa solo si se reserva a una empresa. (Una reserva puede tener 0 o 1
     * empresa, y una empresa puede tener muchas reservas)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", updatable = false)
    private Empresa empresa;

    /**
     * Persona que recibe los cuidados. Debe pertenecer al cliente. [QUITAR SI AL
     * FINAL LO HACEMOS TIPO GLOVO]
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_cuidada_id", nullable = false, updatable = false)
    private PersonaCuidada personaCuidada;

    /** Fecha de inicio de la reserva */
    @Column(name = "fecha_inicio", nullable = false, updatable = false)
    private Instant fechaInicio;

    /** Fecha en la que la reserva acaba */
    @Column(name = "fecha_fin", nullable = false, updatable = false)
    private Instant fechaFin;

    /** Estado en el que está la reserva {@link EstadoReserva} */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = Config.MAX_LONGITUD_ESTADO)
    private EstadoReserva estado;

    /** Precio que paga el cliente + comisión de YouCare. */
    @Column(name = "precio_total", nullable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal precioTotal;

    /** Notas del cliente para el cuidador/empresa. No se requiere. */
    @Column(length = Config.MAX_LONGITUD_NOTAS_RESERVA)
    private String notas;

    /** Fecha en la que la reserva se crea */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    /** Fecha de actualización de la reserva */
    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant fechaActualizacion;

    // ========== CONSTRUCTORES ===========

    /** Constructor sin argumentos requerido por JPA. No usar de forma directa. */
    protected Reserva() {
    }

    // quitar PersonaCuidada se si aplica el estilo glovo
    /**
     * Constructor ppara reserva. No se usa de forma directa, dependera de si hay
     * cuidador o empresa.
     * 
     * @param cliente        cliente de la reserva
     * @param cuidador       cuidador de la reserva (si lo hay)
     * @param empresa        empresa de la reserva (si lo hay)
     * @param personaCuidada persona que se va a cuidar
     * @param fechaInicio    fecha de inicio de la reserva
     * @param fechaFin       finalización de la reserva
     * @param precioTotal    coste final de la reserva
     */
    private Reserva(Cliente cliente, Cuidador cuidador, Empresa empresa, PersonaCuidada personaCuidada,
            Instant fechaInicio, Instant fechaFin, BigDecimal precioTotal) {
        this.cliente = cliente;
        this.cuidador = cuidador;
        this.empresa = empresa;
        this.personaCuidada = personaCuidada;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.precioTotal = precioTotal;
        this.estado = EstadoReserva.PENDIENTE;
    }

}
