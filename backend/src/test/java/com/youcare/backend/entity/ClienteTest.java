package com.youcare.backend.entity;

import com.youcare.backend.entity.enums.Rol;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("jormalla@prueba.com", "contraseniaprueba123hash", "Jorge", "Martin",
                LocalDate.of(1998, 12, 15), "600000000");
    }

    @Test
    void tieneRolCliente() {
        assertEquals(Rol.CLIENTE, cliente.getRol());
    }

    @Test
    void direccionYCiudadEmpiezanVacias() {
        assertNull(cliente.getDireccion());
        assertNull(cliente.getCiudad());
    }

    @Test
    void permiteCambiarDireccionYCiudad() {
        cliente.setDireccion("Paseo Cano 1");
        cliente.setCiudad("Granada");
        assertEquals("Paseo Cano 1", cliente.getDireccion());
        assertEquals("Granada", cliente.getCiudad());
    }
}
