package com.youcare.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Mensaje;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
    /**
     * Métodos para listar los 50 últimos mensajes asociados a un chat
     * 
     * @param chatId id del chat
     * @return devueve los 50 últimos mensajes del chat
     */
    List<Mensaje> findTop50ByChatIdOrderByFechaEnvioDesc(Long chatId);

    /**
     * Método para contar los mensaje sque no se han leido de un chat según un
     * usuario
     * 
     * @param chatId    id del chat
     * @param usuarioId id del usuario
     * @return devuelve la cantidad de mensajes sin leer de ese chat por parte del
     *         usuario
     */
    long countByChatIdAndEmisorIdNotAndFechaLecturaIsNull(Long chatId, Long usuarioId);
}
