package com.youcare.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.PersonaCuidada;

public interface PersonaCuidadaRepository extends JpaRepository<PersonaCuidada, Long> {
    /**
     * Método para listar personas cuidadas según el cliente asociado (un cliente
     * puede tener varias personas a cuidar registradas)
     * 
     * @param clienteId identificador del cliente
     * @return devuelve las personas cuidadas asociadas al cliente
     */
    List<PersonaCuidada> findByClienteId(Long clienteId);

    /**
     * Método para buscar una persona cuidada según el identificador y el id del
     * cliente
     * 
     * @param id        id de la persona cuidada
     * @param clienteId id del cliente
     * @return devuelve una persona cuidada
     */
    Optional<PersonaCuidada> findByIdAndClienteId(Long id, Long clienteId);
}
