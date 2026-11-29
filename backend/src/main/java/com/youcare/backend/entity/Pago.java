package com.youcare.backend.entity;

import jakarta.persistence.Entity;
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

}
