package com.youcare.backend.repository;

import com.youcare.backend.entity.Cliente;
import com.youcare.backend.entity.Cuidador;
import com.youcare.backend.entity.Resenia;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ReseniaRepositoryTest {

    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private CuidadorRepository cuidadores;
    @Autowired
    private ReseniaRepository repo;

    private Cliente cliente;
    private Cuidador cuidador;

    @BeforeEach
    void setUp() {
        cliente = clientes
                .save(new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin",
                        LocalDate.of(1998, 12, 15), "600000000"));
        cuidador = cuidadores
                .save(new Cuidador("Alba@prueba.com", "contraseniahash", "Alba", "Ibañez", "99999999R", "600000001"));
        repo.save(new Resenia(cliente, cuidador, new BigDecimal("4"), null));
    }

    @Test
    void buscaPorAutorYReceptor() {
        assertEquals(1, repo.findByAutorId(cliente.getId()).size());
        assertEquals(1, repo.findByReceptorIdOrderByFechaCreacionDesc(cuidador.getId()).size());
        assertTrue(repo.findByAutorIdAndReceptorId(cliente.getId(), cuidador.getId()).isPresent());
    }

    @Test
    void cuentaYCalculaLaMedia() {
        assertEquals(1, repo.countByReceptorId(cuidador.getId()));
        assertEquals(4.0, repo.mediaDeReseniasDeReceptor(cuidador.getId()), 0.01);
    }

    @Test
    void sinReseniasLaMediaEsNull() {
        assertNull(repo.mediaDeReseniasDeReceptor(-1L));
    }
}