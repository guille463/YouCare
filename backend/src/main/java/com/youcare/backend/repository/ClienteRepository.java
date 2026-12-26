package com.youcare.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    /**
     * Clientes por ciudad
     * 
     * @param ciudad ciudad de los clientes
     * @return devuelve una lista de clientes según la ciudad introducida
     */
    List<Cliente> findByCiudadIgnoreCase(String ciudad);
}
