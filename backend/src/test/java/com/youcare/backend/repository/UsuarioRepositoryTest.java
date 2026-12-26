package com.youcare.backend.repository;

import com.youcare.backend.entity.Cliente;
import com.youcare.backend.entity.Usuario;
import com.youcare.backend.entity.enums.Rol;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository repo;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = repo.save(new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin",
                LocalDate.of(1998, 12, 15), "600000000"));
    }

    @Test
    void encuentraPorEmail() {
        assertTrue(repo.findByEmail("jormalla@prueba.com").isPresent());
        assertTrue(repo.existsByEmail("jormalla@prueba.com"));
    }

    @Test
    void noEncuentraUnEmailQueNoExiste() {
        assertTrue(repo.findByEmail("nadie@prueba.com").isEmpty());
    }

    @Test
    void filtraPorRol() {
        assertTrue(repo.findByRol(Rol.CLIENTE).contains(usuario));
        assertFalse(repo.findByRol(Rol.ADMIN).contains(usuario));
    }

    @Test
    void encuentraLosInactivos() {
        assertFalse(repo.findByActivoFalse().contains(usuario));
        usuario.setActivo(false);
        assertTrue(repo.findByActivoFalse().contains(usuario));
    }
}