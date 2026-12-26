package com.youcare.backend.entity;

import com.youcare.backend.entity.embeddable.Documento;
import com.youcare.backend.entity.enums.EstadoReserva;
import com.youcare.backend.entity.enums.TipoDocumento;
import com.youcare.backend.exception.ValidacionException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

class ReservaTest {

    private Cliente cliente;
    private Cuidador cuidador;
    private PersonaCuidada persona;
    private Instant inicio;
    private Instant fin;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin", LocalDate.of(1990, 1, 1),
                "600000000");
        cuidador = new Cuidador("luis@prueba.com", "contraseniahash", "Luis", "Mendez", "12345678Z", "600000001");
        ReflectionTestUtils.setField(cliente, "id", 1L); // el id lo pone la BD
        ReflectionTestUtils.setField(cuidador, "id", 2L); // el id lo pone la BD
        Documento dni = new Documento(TipoDocumento.DNI_NIE, "dni.pdf");
        cuidador.aniadirDocumento(dni);
        dni.aprobar();
        cuidador.verificar();
        persona = new PersonaCuidada(cliente, "Pepe", "Lozano", LocalDate.of(1948, 1, 1), "Calle Monagillo", "Granada");
        inicio = Instant.now().plus(1, ChronoUnit.DAYS);
        fin = inicio.plus(2, ChronoUnit.HOURS);
    }

    @Test
    void unaReservaNuevaQuedaPendiente() {
        Reserva reserva = Reserva.reservaCuidador(cliente, cuidador, persona, inicio, fin, BigDecimal.TEN);
        assertEquals(EstadoReserva.PENDIENTE, reserva.getEstado());
    }

    @Test
    void elPrecioCeroEsValido() {
        Reserva reserva = Reserva.reservaCuidador(cliente, cuidador, persona, inicio, fin, BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, reserva.getPrecioTotal());
    }

    @Test
    void unPrecioNegativoLanzaExcepcion() {
        assertThrows(ValidacionException.class,
                () -> Reserva.reservaCuidador(cliente, cuidador, persona, inicio, fin, new BigDecimal("-1")));
    }

    @Test
    void elFinIgualAlInicioLanzaExcepcion() {
        assertThrows(ValidacionException.class,
                () -> Reserva.reservaCuidador(cliente, cuidador, persona, inicio, inicio, BigDecimal.TEN));
    }

    @Test
    void elInicioEnElPasadoLanzaExcepcion() {
        Instant ayer = Instant.now().minus(1, ChronoUnit.DAYS);
        assertThrows(ValidacionException.class,
                () -> Reserva.reservaCuidador(cliente, cuidador, persona, ayer, fin, BigDecimal.TEN));
    }

    @Test
    void pasaPorTodosLosEstadosHastaCompletada() {
        Reserva reserva = Reserva.reservaCuidador(cliente, cuidador, persona, inicio, fin, BigDecimal.TEN);
        reserva.confirmar();
        reserva.iniciar();
        reserva.completar();
        assertEquals(EstadoReserva.COMPLETADA, reserva.getEstado());
    }

    @Test
    void noSePuedeCompletarUnaReservaPendiente() {
        Reserva reserva = Reserva.reservaCuidador(cliente, cuidador, persona, inicio, fin, BigDecimal.TEN);
        assertThrows(ValidacionException.class, () -> reserva.completar());
    }
}
