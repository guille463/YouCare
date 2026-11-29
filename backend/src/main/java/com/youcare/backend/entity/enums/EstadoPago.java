package com.youcare.backend.entity.enums;

/**
 * 
 * EstadoPago es el estado de un pago en la pasarela de pago
 */
public enum EstadoPago {
    /** Se inicia el pago pero falta confirmación de la pasarela */
    PENDIENTE,
    /** La pasarela confirma el pago */
    COMPLETADO,
    /** La operación de pago fallo por algún motivo. O lo rechazó la pasarela */
    FALLIDO,
    /** El dinero pagado se devuelve al cliente */
    REEMBOLSADO
}
