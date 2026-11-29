package com.youcare.backend.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.youcare.backend.config.Config;
import com.youcare.backend.entity.enums.Rol;
import com.youcare.backend.exception.ValidacionException;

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

    // ========== CONSTRUCTORES ===========

    /**
     * Requerido por JPA.
     */
    protected Resenia() {
    }

    /**
     * @param autor      cliente que escribe la reseña
     * @param receptor   cuidador o empresa reseñado
     * @param puntuacion de 0 a 5, con un decimal como máximo (por ejemplo 2.5)
     * @param comentario opinión opcional. En blanco se guarda como {@code null}
     * 
     * @throws ValidacionException si falta el autor o el receptor, el receptor no
     *                             es un cuidador ni una empresa, o la puntuación
     *                             o el comentario no son válidos
     */
    public Resenia(Cliente autor, Usuario receptor, BigDecimal puntuacion, String comentario) {
        // Autor no debe ser null
        if (autor == null) {
            throw new ValidacionException("autor", "El autor es obligatorio");
        }
        // Receptor no debe ser null
        if (receptor == null) {
            throw new ValidacionException("receptor", "El receptor es obligatorio");
        }
        // Debe el receptor ser un cuidador o empresa
        if (receptor.getRol() != Rol.CUIDADOR && receptor.getRol() != Rol.EMPRESA) {
            throw new ValidacionException("receptor", "Solo se puede reseñar a un cuidador o a una empresa");
        }
        this.autor = autor;
        this.receptor = receptor;
        setPuntuacion(puntuacion);
        setComentario(comentario);
    }

    // ============= GETTERS & SETTERS ================= //

}
