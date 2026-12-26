package com.youcare.backend.entity;

import com.youcare.backend.entity.enums.EstadoPago;
import com.youcare.backend.exception.ValidacionException;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PagoTest {

    private Reserva reserva;
    private Pago pago;

    @BeforeEach
    void setUp() {
        reserva = new Reserva(); // a Pago solo le importa que no sea null
        pago = new Pago(reserva, new BigDecimal("100"), new BigDecimal("10"));
    }

    @Test
    void calculaLoQueRecibeElProveedor() {
        assertEquals(new BigDecimal("90"), pago.getImporteProveedor());
    }

    @Test
    void unImporteCeroLanzaExcepcion() {
        assertThrows(ValidacionException.class, () -> new Pago(reserva, BigDecimal.ZERO, BigDecimal.ZERO));
    }

    @Test
    void laComisionPuedeSerIgualAlImporte() {
        Pago p = new Pago(reserva, BigDecimal.TEN, BigDecimal.TEN);
        assertEquals(BigDecimal.ZERO, p.getImporteProveedor());
    }

    @Test
    void laComisionNoPuedeSuperarElImporte() {
        assertThrows(ValidacionException.class, () -> new Pago(reserva, BigDecimal.ONE, BigDecimal.TEN));
    }

    @Test
    void completarYReembolsar() {
        pago.completar("ref-1");
        assertEquals(EstadoPago.COMPLETADO, pago.getEstado());
        pago.reembolsar();
        assertEquals(EstadoPago.REEMBOLSADO, pago.getEstado());
    }

    @Test
    void noSePuedeReembolsarUnPagoPendiente() {
        assertThrows(ValidacionException.class, () -> pago.reembolsar());
    }
}
