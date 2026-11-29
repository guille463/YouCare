package com.youcare.backend.entity;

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
public class Resenia {

}
