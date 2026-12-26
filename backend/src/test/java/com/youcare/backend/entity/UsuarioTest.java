package com.youcare.backend.entity;

import com.youcare.backend.config.Config;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Cliente("jormalla@prueba.com", "hash", "Jorge", "Martin", LocalDate.of(1998, 12, 15),
                "600000000");
    }

    @Test
    void usuarioNuevoEstaActivoYSinStrikes() {
        assertTrue(usuario.isActivo());
        assertFalse(usuario.isEmailVerificado());
        assertEquals(0, usuario.getStrikes());
    }

    @Test
    void elEmailSeGuardaEnMinusculas() {
        usuario.setEmail("  JORMALLA@Prueba.COM ");
        assertEquals("jormalla@prueba.com", usuario.getEmail());
    }

    @Test
    void conUnStrikeSigueActivo() {
        usuario.aniadirStrike();
        assertEquals(1, usuario.getStrikes());
        assertTrue(usuario.isActivo());
    }

    @Test
    void alLlegarAlMaximoSeDesactivaYNoPasaDeAhi() {
        for (int i = 0; i < Config.MAX_STRIKES + 1; i++) {
            usuario.aniadirStrike();
        }
        assertEquals(Config.MAX_STRIKES, usuario.getStrikes());
        assertFalse(usuario.isActivo());
    }

    @Test
    void losStrikesNoBajanDeCero() {
        usuario.quitarStrike();
        assertEquals(0, usuario.getStrikes());
    }
}