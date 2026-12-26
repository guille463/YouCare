package com.youcare.backend.repository;

import com.youcare.backend.entity.Chat;
import com.youcare.backend.entity.Cliente;
import com.youcare.backend.entity.Cuidador;
import com.youcare.backend.entity.Mensaje;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MensajeRepositoryTest {

    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private CuidadorRepository cuidadores;
    @Autowired
    private ChatRepository chats;
    @Autowired
    private MensajeRepository repo;

    private Cliente cliente;
    private Cuidador cuidador;
    private Chat chat;

    @BeforeEach
    void setUp() {
        cliente = clientes
                .save(new Cliente("jormalla@prueba.com", "contraseniahash", "Jorge", "Martin",
                        LocalDate.of(1998, 12, 15), "600000000"));
        cuidador = cuidadores
                .save(new Cuidador("Sara@prueba.com", "contraseniahash", "Sara", "Gorda", "99999999R", "600000001"));
        chat = chats.save(Chat.conCuidador(cliente, cuidador));
    }

    @Test
    void devuelveComoMucho50Mensajes() {
        for (int i = 0; i < 51; i++) {
            repo.save(new Mensaje(chat, cliente, "Hola " + i));
        }
        assertEquals(50, repo.findTop50ByChatIdOrderByFechaEnvioDesc(chat.getId()).size());
    }

    @Test
    void cuentaLosNoLeidosDelOtro() {
        repo.save(new Mensaje(chat, cuidador, "Hola"));
        assertEquals(1, repo.countByChatIdAndEmisorIdNotAndFechaLecturaIsNull(chat.getId(), cliente.getId()));
        assertEquals(0, repo.countByChatIdAndEmisorIdNotAndFechaLecturaIsNull(chat.getId(), cuidador.getId()));
    }
}