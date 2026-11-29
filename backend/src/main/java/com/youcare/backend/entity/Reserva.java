package com.youcare.backend.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import com.youcare.backend.config.Config;
import com.youcare.backend.entity.enums.EstadoEnEmpresa;
import com.youcare.backend.entity.enums.EstadoReserva;
import com.youcare.backend.entity.enums.EstadoVerificacion;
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
import jakarta.persistence.PreUpdate;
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

    /**
     * Crea una reserva con un cuidador.
     *
     * @param cliente        cliente de la reserva
     * @param cuidador       cuidador de la reserva
     * @param personaCuidada persona cuidada de la reserva
     * @param fechaInicio    comienzo de la reserva
     * @param fechaFin       fin de la reserva
     * @param precioTotal    precio total de la reserva
     * 
     * @throws ValidacionException si falta algún dato, el periodo o el precio no
     *                             son válidos, la persona cuidada no es del
     *                             cliente, el cuidador no está verificado o
     *                             trabaja activo en una empresa
     */
    public static Reserva reservaCuidador(Cliente cliente, Cuidador cuidador, PersonaCuidada personaCuidada,
            Instant fechaInicio, Instant fechaFin, BigDecimal precioTotal) {
        // Valida que los datos sean correctos
        validarDatosReserva(cliente, personaCuidada, fechaInicio, fechaFin, precioTotal);
        // Comprueba que el cuidador no sea null
        if (cuidador == null) {
            throw new ValidacionException("cuidador", "El cuidador es obligatorio");
        }
        // El cuidador no debe estar en una empresa
        if (cuidador.getEmpresa() != null && cuidador.getEstadoEnEmpresa() == EstadoEnEmpresa.ACTIVO) {
            throw new ValidacionException("cuidador",
                    "El cuidador trabaja para una empresa: hay que reservar a través de la empresa");
        }
        // El cuidador no está verificado
        if (cuidador.getEstadoVerificacion() != EstadoVerificacion.VERIFICADO) {
            throw new ValidacionException("cuidador", "El cuidador no está verificado");
        }
        // Se crea la reserva
        return new Reserva(cliente, cuidador, null, personaCuidada, fechaInicio, fechaFin, precioTotal);
    }

    /**
     * Crea una reserva con una empresa.
     * 
     * @param cliente        cliente de la reserva
     * @param empresa        empresa de la reserva
     * @param personaCuidada persona cuidada de la reserva
     * @param fechaInicio    comienzo de la reserva
     * @param fechaFin       fin de la reserva
     * @param precioTotal    precio total de la reserva
     * 
     * @throws ValidacionException si falta algún dato, el periodo o el precio no
     *                             son válidos, la persona cuidada no es del
     *                             cliente o la empresa no está verificada
     */
    public static Reserva reservaEmpresa(Cliente cliente, Empresa empresa, PersonaCuidada personaCuidada,
            Instant fechaInicio, Instant fechaFin, BigDecimal precioTotal) {
        // Valida los datos
        validarDatosReserva(cliente, personaCuidada, fechaInicio, fechaFin, precioTotal);
        // Empresa no debe ser null
        if (empresa == null) {
            throw new ValidacionException("empresa", "La empresa es obligatoria");
        }
        // La empresa ha de estar verificada
        if (empresa.getEstadoVerificacion() != EstadoVerificacion.VERIFICADO) {
            throw new ValidacionException("empresa", "La empresa no está verificada");
        }
        // Crea la reserva
        return new Reserva(cliente, null, empresa, personaCuidada, fechaInicio, fechaFin, precioTotal);
    }

    // ========== GETTERS & SETTERS ========= //

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    /**
     * 
     * @return Devuelve el cuidador. Null si no hay y es una empresa
     */
    public Cuidador getCuidador() {
        return cuidador;
    }

    /**
     * 
     * @return Devuelve la empresa. Null si no hay y es un cuidador
     */
    public Empresa getEmpresa() {
        return empresa;
    }

    public PersonaCuidada getPersonaCuidada() {
        return personaCuidada;
    }

    public Instant getFechaInicio() {
        return fechaInicio;
    }

    public Instant getFechaFin() {
        return fechaFin;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public BigDecimal getPrecioTotal() {
        return precioTotal;
    }

    /**
     * 
     * @return puede devolver null si no hay notas o indicaciones en la reserva
     */
    public String getNotas() {
        return notas;
    }

    /**
     * @param notas indicaciones para el cuidador/empresa. En blanco se guarda como
     *              {@code null}
     * @throws ValidacionException si supera
     *                             {@link Config#MAX_LONGITUD_NOTAS_RESERVA}
     */
    public void setNotas(String notas) {
        if (notas == null || notas.isBlank()) {
            this.notas = null;
            return;
        }
        if (notas.strip().length() > Config.MAX_LONGITUD_NOTAS_RESERVA) {
            throw new ValidacionException("notas",
                    "Las notas no pueden superar " + Config.MAX_LONGITUD_NOTAS_RESERVA + " caracteres");
        }
        this.notas = notas.strip();
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public Instant getFechaActualizacion() {
        return fechaActualizacion;
    }

    // ============ MÉTODOS ============ //

    /**
     * Al crearse la reserva se genera la fecha de creación y la de actualización
     */
    @PrePersist
    private void alCrear() {
        Instant ahora = Instant.now();
        this.fechaCreacion = ahora;
        this.fechaActualizacion = ahora;
    }

    /**
     * Se actualiza la fecha de actualización al actualizarse. Osea con cualquier
     * cambio
     */
    @PreUpdate
    private void alActualizar() {
        this.fechaActualizacion = Instant.now();
    }

    /**
     * Método para validar que los datos de la reserva cumplan con los requisitos
     * 
     * @param cliente        cliente de la reserva
     * @param personaCuidada persona cuidada de la reserva
     * @param fechaInicio    comienzo de la reserva
     * @param fechaFin       fin de la reserva
     * @param precioTotal    precio total de la reserva
     */
    private static void validarDatosReserva(Cliente cliente, PersonaCuidada personaCuidada, Instant fechaInicio,
            Instant fechaFin, BigDecimal precioTotal) {

        // CLIENTE Y PERSONA CUIDADA (quitar si lo hacemos modo glovo) NO DEBEN SER NULL
        if (cliente == null) {
            throw new ValidacionException("cliente", "El cliente es obligatorio");
        }
        if (personaCuidada == null) {
            throw new ValidacionException("personaCuidada", "La persona cuidada es obligatoria");
        }

        // COMPARA QUE LA PERSONA CUIDADA TENGA UN CLIENTE ASOCIADO Y ESTE COINCIDA CON
        // EL CLIENTE
        Cliente responsable = personaCuidada.getCliente();
        if (responsable == null || cliente.getId() == null
                || !Objects.equals(cliente.getId(), responsable.getId())) {
            throw new ValidacionException("personaCuidada", "La persona cuidada no pertenece al cliente");
        }
        // LAS FECHAS DE INICIO Y FIN NO DEBEN SER NULL
        if (fechaInicio == null || fechaFin == null) {
            throw new ValidacionException("fechaInicio", "Las fechas de inicio y fin son obligatorias");
        }
        // COMPRUEBA QUE LAS HORAS SEAN COHERENTES
        if (fechaInicio.isBefore(Instant.now())) {
            throw new ValidacionException("fechaInicio", "La fecha de inicio no puede estar en el pasado");
        }
        if (!fechaFin.isAfter(fechaInicio)) {
            throw new ValidacionException("fechaFin", "La fecha de fin debe ser posterior a la de inicio");
        }

        // COMPRUEBA QUE EL PRECIO TOTAL NO SEA NEGATIVO
        if (precioTotal == null || precioTotal.signum() < 0) {
            throw new ValidacionException("precioTotal", "El precio total no puede ser negativo");
        }
    }

    /**
     * 
     * @return el cuidador o la empresa
     */
    public Usuario getProveedor() {
        return cuidador != null ? cuidador : empresa;
    }

    /**
     *
     * @return {@code true} si el usuario es el cliente o el proveedor
     */
    public boolean esParticipante(Usuario usuario) {
        // Porque jpa a veces devuelve poxys y no el objeto - comparo por id
        if (usuario == null || usuario.getId() == null) {
            return false;
        }
        return usuario.getId().equals(cliente.getId())
                || usuario.getId().equals(getProveedor().getId());
    }

    /**
     * Método para cambiar el estado de una reserva
     * 
     * @param nuevo      estado al que se quiere poner la reserva
     * @param permitidos estados que puede tener la reserva si quiere pasar al
     *                   estado indicado en nuevo
     */
    private void cambiarEstado(EstadoReserva nuevo, EstadoReserva... permitidos) {
        for (EstadoReserva permitido : permitidos) {
            if (estado == permitido) {
                this.estado = nuevo;
                return;
            }
        }
        throw new ValidacionException("estado",
                "No se puede pasar una reserva de " + estado + " a " + nuevo);
    }

    /**
     * 
     * El proveedor acepta la reserva. {@code PENDIENTE} -> {@code CONFIRMADA}.
     */
    public void confirmar() {
        cambiarEstado(EstadoReserva.CONFIRMADA, EstadoReserva.PENDIENTE);
    }

    /**
     * 
     * El proveedor la rechaza. {@code PENDIENTE} -> {@code RECHAZADA}.
     */
    public void rechazar() {
        cambiarEstado(EstadoReserva.RECHAZADA, EstadoReserva.PENDIENTE);
    }

    /**
     * 
     * Empieza el servicio. {@code CONFIRMADA} -> {@code EN_CURSO}.
     */
    public void iniciar() {
        cambiarEstado(EstadoReserva.EN_PROCESO, EstadoReserva.CONFIRMADA);
    }

    /**
     * 
     * Termina el servicio. {@code EN_CURSO} -> {@code COMPLETADA}.
     */
    public void completar() {
        cambiarEstado(EstadoReserva.COMPLETADA, EstadoReserva.EN_PROCESO);
    }

    /**
     * 
     * Cancela la reserva. Solo se puede antes de que empiece el servicio.
     */
    public void cancelar() {
        cambiarEstado(EstadoReserva.CANCELADA, EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);
    }

}
