package com.youcare.backend.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.youcare.backend.config.Config;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Reseña que un {@link Cliente} deja sobre un {@link Cuidador} o una
 * {@link Empresa}, al estilo de las reseñas de Google.
 * <p>
 * Tiene un autor, un receptor, una puntuación de 0 a 5 (con un decimal como
 * máximo, por ejemplo 2,5) y un comentario opcional. Cada cliente solo puede
 * tener una reseña por receptor (lo garantiza también el UNIQUE de la BD);
 * si cambia de opinión, edita la que ya tiene.
 * </p>
 * <p>
 * No está ligada a una reserva: igual que el {@link Chat}, es independiente.
 * Si hay que exigir una reserva completada para poder reseñar, es una
 * comprobación del Service.
 * </p>
 */
@Entity
@Table(name = "resenia")
public class Resenia {

    /** PK */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Cliente que escribe la reseña. Un reseña solo puede tener un autor - cliente.
     * Un cliente puede redactar muchas reseñas
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false, updatable = false)
    private Cliente autor;

    /**
     * Cuidador o empresa que recibe la reseña. Una proveedor puede tener muchas
     * reseñas, Pero una reseña solo puede tener un como objetivo un proveedor
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receptor_id", nullable = false, updatable = false)
    private Usuario receptor;

    /**
     * De {@link Config#MIN_RESENIA} a
     * {@link Config#MAX_RESENIA}, con un decimal.
     */
    @Column(nullable = false, precision = 2, scale = Config.MAX_DECIMALES_RESENIA)
    private BigDecimal puntuacion;

    /** Opinión en texto libre. Opcional. */
    @Column(length = Config.MAX_LONGITUD_COMENTARIO_RESENIA)
    private String comentario;

    /** Fecha en la que se crea la reseña */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;
}
