package com.youcare.backend.entity.enums;

/**
 * 
 * ENUM que indica los estados de una {@link#Reserva]
 * <p>
 * Flujo de la reserva: PENDIENTE -> CONFIRMADA -> EN_PROCESO -> COMPLETADA o
 * RECHAZADA. CANCELADA si se cancela antes de empezar el servicio
 * </p>
 */
public enum EstadoReserva {
    /**
     * La crea el cliente, se pone a la espera de que el cuidador/empresa la acepte
     */
    PENDIENTE,
    /** El cuidador o empresa acepta */
    CONFIRMADA,
    /** Comienza el servicio */
    EN_PROCESO,
    /** El servicio termina con éxito */
    COMPLETADA,
    /** El cuidador/ rechaza la reserva */
    RECHAZADA,
    /** Cancela antes de empezar el servicio */
    CANCELADA
}
