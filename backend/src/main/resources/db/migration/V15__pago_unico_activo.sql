CREATE UNIQUE INDEX uk_pago_reserva_activo
    ON pago (reserva_id)
    WHERE estado IN ('PENDIENTE', 'COMPLETADO');