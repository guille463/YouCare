package com.youcare.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Cuidador;
import com.youcare.backend.entity.enums.EstadoEnEmpresa;
import com.youcare.backend.entity.enums.EstadoVerificacion;

public interface CuidadorRepository extends JpaRepository<Cuidador, Long> {
    /**
     * Busca un cuidador por dni o nie
     * 
     * @param dniNie documento que identifica al cuidador
     * @return devuelve un cuidador si lo encuentra
     */
    Optional<Cuidador> findByDniNie(String dniNie);

    /**
     * Comprueba si un cuidador existe
     * 
     * @param dniNie documento que identifica al cuidador
     * @return {@code true} si existe, {@code false} si no existe
     */
    boolean existsByDniNie(String dniNie);

    /**
     * Método para encontrar cuidadores según su estado de verificación
     * 
     * @param estado estado de verificación del cuidador
     * @return devuelve una lista de cuidadores
     */
    List<Cuidador> findByEstadoVerificacion(EstadoVerificacion estado);

    /**
     * Lista los cuidadores pertenecientes a una empresa determinada
     * 
     * @param empresaId identificador de la empresa
     * @return devuelve la lista de cuidadores de la empresa
     */
    List<Cuidador> findByEmpresaId(Long empresaId);

    /**
     * Lista los ciudadores de una empresa determinada y con un estado en la empresa
     * en concreto
     * 
     * @param empresaId id de la empresa
     * @param estado    estado en la empresa por parte del cuidador
     * @return devuelve una lista de cuidadores
     */
    List<Cuidador> findByEmpresaIdAndEstadoEnEmpresa(Long empresaId, EstadoEnEmpresa estado);
}