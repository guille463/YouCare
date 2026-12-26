package com.youcare.backend.repository;

import com.youcare.backend.entity.Cuidador;
import com.youcare.backend.entity.enums.EstadoEnEmpresa;
import com.youcare.backend.entity.enums.EstadoVerificacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CuidadorRepositoryTest {

    @Autowired
    private CuidadorRepository cuidadores;

    private Cuidador cuidador;

    @BeforeEach
    void setUp() {
        cuidador = cuidadores.save(
                new Cuidador("pereira@prueba.com", "contraseniahash", "Luis", "Pereira", "99999999R", "600000001"));
    }

    @Test
    void buscaPorDni() {
        assertTrue(cuidadores.findByDniNie("99999999R").isPresent());
        assertTrue(cuidadores.existsByDniNie("99999999R"));
    }

    @Test
    void unDniQueNoExiste() {
        assertFalse(cuidadores.existsByDniNie("00000000X"));
    }

    @Test
    void buscaPorEstadoDeVerificacion() {
        assertTrue(cuidadores.findByEstadoVerificacion(EstadoVerificacion.SIN_SUBIR).contains(cuidador));
    }

    @Test
    void unaEmpresaSinCuidadoresDevuelveListaVacia() {
        assertTrue(cuidadores.findByEmpresaId(-1L).isEmpty());
        assertTrue(cuidadores.findByEmpresaIdAndEstadoEnEmpresa(-1L, EstadoEnEmpresa.ACTIVO).isEmpty());
    }
}
