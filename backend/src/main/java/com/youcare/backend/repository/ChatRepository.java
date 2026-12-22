package com.youcare.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Chat;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    /**
     * Método para listar los chats asociados a un cliente ordenados por fecha del
     * último mensaje escrito (de forma descendente)
     * 
     * @param clienteId id del cliente
     * @return devuelve una lista de chats, asociados
     */
    List<Chat> findByClienteIdOrderByFechaUltimoMensajeDesc(Long clienteId);

    /**
     * Método para listar los chats asociados a un cuidador ordenados por fecha del
     * último mensaje de forma descendente
     * 
     * @param cuidadorId id del cuidador
     * @return devuelve la lista de chats asociados
     */
    List<Chat> findByCuidadorIdOrderByFechaUltimoMensajeDesc(Long cuidadorId);

    /**
     * Método para listar los chats asociados a una empresa ordenados por ultimo
     * mensaje descendente
     * 
     * @param empresaId id de la empresa
     * @return devuelve los chats asociados
     */
    List<Chat> findByEmpresaIdOrderByFechaUltimoMensajeDesc(Long empresaId);

    /**
     * Método para buscar un chat al completo según el id del cliente y del
     * cuidador
     * 
     * @param clienteId  id del cliente
     * @param cuidadorId id del cuidador
     * @return devuelve el chat
     */
    Optional<Chat> findByClienteIdAndCuidadorId(Long clienteId, Long cuidadorId);

    /**
     * Método para buscar un chat según su id de cliente y de empresa
     * 
     * @param clienteId id del cliente
     * @param empresaId id de la empresa
     * @return devuelve el chat asociado
     */
    Optional<Chat> findByClienteIdAndEmpresaId(Long clienteId, Long empresaId);
}