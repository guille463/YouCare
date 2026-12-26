package com.youcare.backend.repository;

import com.youcare.backend.entity.Empresa;
import com.youcare.backend.entity.enums.EstadoVerificacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmpresaRepositoryTest {

    @Autowired
    private EmpresaRepository repo;

    private Empresa empresa;

    @BeforeEach
    void setUp() {
        empresa = repo.save(new Empresa("mikea@prueba.com", "mikeahash", "Eva", "Jiménez", "Mikea SL", "B99999999", "958000000"));
    }

    @Test
    void buscaPorCif() {
        assertTrue(repo.findByCif("B99999999").isPresent());
        assertTrue(repo.existsByCif("B99999999"));
    }

    @Test
    void unCifQueNoExiste() {
        assertFalse(repo.existsByCif("B00000000"));
    }

    @Test
    void buscaPorEstadoDeVerificacion() {
        assertTrue(repo.findByEstadoVerificacion(EstadoVerificacion.SIN_SUBIR).contains(empresa));
    }
}
