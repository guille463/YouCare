package com.youcare.backend.entity;

import com.youcare.backend.exception.ValidacionException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReseniaTest {

    private Cliente cliente;
    private Cuidador cuidador;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin", LocalDate.of(1998, 12, 15),
                "600000000");
        cuidador = new Cuidador("cuidador@prueba.com", "contraseniahash", "Mari Carmen", "Espejo", "12345678Z",
                "600000001");
    }

    @Test
    void guardaPuntuacionYComentario() {
        Resenia resenia = new Resenia(cliente, cuidador, new BigDecimal("4.5"), "Muy bien");
        assertEquals(new BigDecimal("4.5"), resenia.getPuntuacion());
        assertEquals("Muy bien", resenia.getComentario());
    }

    @Test
    void admiteLosLimitesCeroYCinco() {
        assertDoesNotThrow(() -> new Resenia(cliente, cuidador, new BigDecimal("0"), null));
        assertDoesNotThrow(() -> new Resenia(cliente, cuidador, new BigDecimal("5"), null));
    }

    @Test
    void fueraDeRangoLanzaExcepcion() {
        assertThrows(ValidacionException.class, () -> new Resenia(cliente, cuidador, new BigDecimal("-0.1"), null));
        assertThrows(ValidacionException.class, () -> new Resenia(cliente, cuidador, new BigDecimal("5.1"), null));
    }

    @Test
    void dosDecimalesLanzaExcepcion() {
        assertThrows(ValidacionException.class, () -> new Resenia(cliente, cuidador, new BigDecimal("2.55"), null));
    }

    @Test
    void unComentarioEnBlancoSeGuardaComoNull() {
        Resenia resenia = new Resenia(cliente, cuidador, BigDecimal.ONE, "   ");
        assertNull(resenia.getComentario());
    }

    @Test
    void noSePuedeReseniarAUnCliente() {
        assertThrows(ValidacionException.class, () -> new Resenia(cliente, cliente, BigDecimal.ONE, null));
    }
}