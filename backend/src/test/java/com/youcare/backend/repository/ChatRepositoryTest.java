package com.youcare.backend.repository;

import com.youcare.backend.entity.Chat;
import com.youcare.backend.entity.Cliente;
import com.youcare.backend.entity.Cuidador;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ChatRepositoryTest {

    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private CuidadorRepository cuidadores;
    @Autowired
    private ChatRepository repo;

    private Cliente cliente;
    private Cuidador cuidador;
    private Chat chat;

    @BeforeEach
    void setUp() {
        Cliente nuevo = new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin",
                LocalDate.of(1980, 1, 1),
                "600000000");
        cliente = clientes.save(nuevo);
        cuidador = cuidadores.save(
                new Cuidador("Emilio@prueba.com", "contraseniahash", "Emilio", "Mendez", "99999999R", "600000001"));
        chat = repo.save(Chat.conCuidador(cliente, cuidador));
    }

    @Test
    void buscaLosChatsDelClienteYDelCuidador() {
        assertEquals(1, repo.findByClienteIdOrderByFechaUltimoMensajeDesc(cliente.getId()).size());
        assertEquals(1, repo.findByCuidadorIdOrderByFechaUltimoMensajeDesc(cuidador.getId()).size());
    }

    @Test
    void buscaElChatEntreLosDos() {
        assertTrue(repo.findByClienteIdAndCuidadorId(cliente.getId(), cuidador.getId()).isPresent());
    }

    @Test
    void sinChatConUnaEmpresaDevuelveVacio() {
        assertTrue(repo.findByClienteIdAndEmpresaId(cliente.getId(), -1L).isEmpty());
        assertTrue(repo.findByEmpresaIdOrderByFechaUltimoMensajeDesc(-1L).isEmpty());
    }
}
