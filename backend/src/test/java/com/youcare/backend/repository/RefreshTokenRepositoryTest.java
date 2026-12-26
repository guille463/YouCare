package com.youcare.backend.repository;

import com.youcare.backend.entity.Cliente;
import com.youcare.backend.entity.RefreshToken;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RefreshTokenRepositoryTest {

    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private RefreshTokenRepository repo;

    private Cliente cliente;
    private RefreshToken token;

    @BeforeEach
    void setUp() {
        cliente = clientes.save(new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin",
                LocalDate.of(1998, 12, 15), "600000000"));
        token = repo.save(new RefreshToken(cliente, "e".repeat(64)));
    }

    @Test
    void buscaPorHash() {
        assertTrue(repo.findByHashToken("e".repeat(64)).isPresent());
        assertTrue(repo.findByHashToken("f".repeat(64)).isEmpty());
    }

    @Test
    void buscaLosDelUsuario() {
        assertEquals(1, repo.findByUsuarioIdAndFechaRevocacionIsNull(cliente.getId()).size());
    }

    @Test
    void noBorraUnTokenSinCaducar() {
        repo.deleteByFechaExpiracionBefore(Instant.now());
        assertTrue(repo.findByHashToken("e".repeat(64)).isPresent());
    }

    @Test
    void borraLosCaducadosAntesDeLaFecha() {
        Instant despues = token.getFechaExpiracion().plusSeconds(60);
        repo.deleteByFechaExpiracionBefore(despues);
        assertTrue(repo.findByHashToken("e".repeat(64)).isEmpty());
    }
}