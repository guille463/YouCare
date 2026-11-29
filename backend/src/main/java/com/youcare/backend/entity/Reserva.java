package com.youcare.backend.entity;

import jakarta.persistence.Entity;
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

}
