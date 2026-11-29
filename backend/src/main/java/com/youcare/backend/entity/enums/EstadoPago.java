package com.youcare.backend.entity.enums;

/**
 * 
 * ENUM que indica los estados de una {@link#Reserva]
 * <p>
 * Flujo de la reserva: PENDIENTE -> CONFIRMADA -> EN_PROCESO -> ACEPTADA o
 * RECHAZADA
 * </p>
 */
public enum EstadoPago {
    PENDIENTE,
    CONFIRMADA,
    EN_PROCESO,
    ACEPTADA,
    RECHAZADA
}
