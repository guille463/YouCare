package com.youcare.backend.entity;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PersonaCuidadaTest {

    private Cliente cliente;
    private PersonaCuidada persona;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("cliente@prueba.com", "contraseniahash", "Roberto", "Lopez", LocalDate.of(1980, 1, 1),
                "600000000");
        persona = new PersonaCuidada(cliente, "Pepe", "Coronado", LocalDate.of(1940, 1, 1), "Calle Inventada",
                "Granada");
    }

    @Test
    void guardaSusDatos() {
        assertEquals(cliente, persona.getCliente());
        assertEquals("Pepe", persona.getNombre());
        assertEquals("Granada", persona.getCiudad());
    }

    @Test
    void necesidadesEsOpcional() {
        assertNull(persona.getNecesidades());
        persona.setNecesidades("Movilidad reducida");
        assertEquals("Movilidad reducida", persona.getNecesidades());
    }
}