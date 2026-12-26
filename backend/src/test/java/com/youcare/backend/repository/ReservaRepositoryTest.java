package com.youcare.backend.repository;

import java.util.List;
import com.youcare.backend.entity.Cliente;
import com.youcare.backend.entity.Cuidador;
import com.youcare.backend.entity.PersonaCuidada;
import com.youcare.backend.entity.Reserva;
import com.youcare.backend.entity.embeddable.Documento;
import com.youcare.backend.entity.enums.EstadoReserva;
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
class ReservaRepositoryTest {

    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private CuidadorRepository cuidadores;
    @Autowired
    private PersonaCuidadaRepository personas;
    @Autowired
    private ReservaRepository repo;

    private Cliente cliente;
    private Cuidador cuidador;
    private Reserva reserva;
    private Instant inicio;
    private Instant fin;

    @BeforeEach
    void setUp() {
        cliente = clientes
                .save(new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin",
                        LocalDate.of(1998, 12, 15), "600000000"));
        cuidador = new Cuidador("bruce@prueba.com", "contraseniahash", "Bruce", "Wayne", "99999999R", "600000001");
        Documento dni = new Documento(TipoDocumento.DNI_NIE, "dni.pdf");
        cuidador.aniadirDocumento(dni);
        dni.aprobar();
        cuidador.verificar();
        cuidadores.save(cuidador);
        PersonaCuidada persona = personas
                .save(new PersonaCuidada(cliente, "Pepe", "Lozano", LocalDate.of(1960, 1, 1), "Calle Liverpool",
                        "Granada"));
        inicio = Instant.now().plus(1, ChronoUnit.DAYS);
        fin = inicio.plus(2, ChronoUnit.HOURS);
        reserva = repo.save(Reserva.reservaCuidador(cliente, cuidador, persona, inicio, fin, BigDecimal.TEN));
    }

    @Test
    void buscaLasReservasDelClienteYDelCuidador() {
        assertEquals(1, repo.findByClienteIdOrderByFechaInicioDesc(cliente.getId()).size());
        assertEquals(1, repo.findByCuidadorIdOrderByFechaInicioDesc(cuidador.getId()).size());
        assertTrue(repo.findByEmpresaIdOrderByFechaInicioDesc(-1L).isEmpty());
    }

    @Test
    void buscaPorEstadoYPorCliente() {
        assertTrue(repo.findByEstado(EstadoReserva.PENDIENTE).contains(reserva));
        assertTrue(repo.findByIdAndClienteId(reserva.getId(), -1L).isEmpty());
    }

    @Test
    void detectaUnSolape() {
        assertTrue(repo.existsByCuidadorIdAndEstadoInAndFechaInicioLessThanAndFechaFinGreaterThan(cuidador.getId(),
                List.of(EstadoReserva.PENDIENTE), fin, inicio));
    }

    @Test
    void unaReservaQueEmpiezaAlAcabarOtraNoSolapa() {
        assertFalse(repo.existsByCuidadorIdAndEstadoInAndFechaInicioLessThanAndFechaFinGreaterThan(cuidador.getId(),
                List.of(EstadoReserva.PENDIENTE), fin.plusSeconds(3600), fin));
    }
}