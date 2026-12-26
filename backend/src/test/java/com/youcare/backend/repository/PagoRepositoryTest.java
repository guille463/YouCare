package com.youcare.backend.repository;

import java.util.List;
import com.youcare.backend.entity.Cliente;
import com.youcare.backend.entity.Cuidador;
import com.youcare.backend.entity.Pago;
import com.youcare.backend.entity.PersonaCuidada;
import com.youcare.backend.entity.Reserva;
import com.youcare.backend.entity.embeddable.Documento;
import com.youcare.backend.entity.enums.EstadoPago;
import com.youcare.backend.entity.enums.TipoDocumento;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PagoRepositoryTest {

    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private CuidadorRepository cuidadores;
    @Autowired
    private PersonaCuidadaRepository personas;
    @Autowired
    private ReservaRepository reservas;
    @Autowired
    private PagoRepository repo;

    private Reserva reserva;
    private Pago pago;

    @BeforeEach
    void setUp() {
        Cliente cliente = clientes
                .save(new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin",
                        LocalDate.of(1998, 12, 15),
                        "600000000"));
        Cuidador cuidador = new Cuidador("gema@prueba.com", "contraseniahash", "Gema", "Anacardo", "99999999R",
                "600000001");
        Documento dni = new Documento(TipoDocumento.DNI_NIE, "dni.pdf");
        cuidador.aniadirDocumento(dni);
        dni.aprobar();
        cuidador.verificar();
        cuidadores.save(cuidador);
        PersonaCuidada persona = personas
                .save(new PersonaCuidada(cliente, "Pepe", "Botella", LocalDate.of(2001, 1, 1), "Calle San Juan",
                        "Granada"));
        Instant inicio = Instant.now().plus(1, ChronoUnit.DAYS);
        reserva = reservas.save(
                Reserva.reservaCuidador(cliente, cuidador, persona, inicio, inicio.plusSeconds(3600), BigDecimal.TEN));
        pago = new Pago(reserva, BigDecimal.TEN, BigDecimal.ONE);
        pago.completar("ref-prueba");
        repo.save(pago);
    }

    @Test
    void buscaPorReservaYReferencia() {
        assertEquals(1, repo.findByReservaId(reserva.getId()).size());
        assertTrue(repo.findByIdReferenciaPago("ref-prueba").isPresent());
        assertTrue(repo.findByIdReferenciaPago("no-existe").isEmpty());
    }

    @Test
    void compruebaElEstadoDelPago() {
        assertTrue(repo.existsByReservaIdAndEstadoIn(reserva.getId(), List.of(EstadoPago.COMPLETADO)));
        assertFalse(repo.existsByReservaIdAndEstadoIn(reserva.getId(), List.of(EstadoPago.FALLIDO)));
    }
}
