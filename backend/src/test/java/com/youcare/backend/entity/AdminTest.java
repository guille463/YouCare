package com.youcare.backend.entity;

import com.youcare.backend.entity.enums.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest {

    private Admin admin;

    @BeforeEach
    void setUp() {
        admin = new Admin("admin@prueba.com", "hashContrasenia", "Santiago", "Castalleda", "600000000");
    }

    @Test
    void tieneRolAdmin() {
        assertEquals(Rol.ADMIN, admin.getRol());
    }

    @Test
    void departamentoEsOpcional() {
        assertNull(admin.getDepartamento());
        admin.setDepartamento("Atención al cliente");
        assertEquals("Atención al cliente", admin.getDepartamento());
    }
}
