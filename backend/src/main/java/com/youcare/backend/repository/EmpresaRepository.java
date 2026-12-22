package com.youcare.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Empresa;
import com.youcare.backend.entity.enums.EstadoVerificacion;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    /**
     * Método para devolver una empresa segun su cif
     * 
     * @param cif identificador de la empresa (documento)
     * @return devuelve la empresa que corresponda con el cif.
     */
    Optional<Empresa> findByCif(String cif);

    /**
     * Método para comprobar la existencia de una empresa por su cif
     * 
     * @param cif cif de la empresa que se quiere verificar
     * @return devuelve {@code true} si la encuentra, {@code false} si no existe
     */
    boolean existsByCif(String cif);

    /**
     * Método para buscar empresas según su estado de verificación
     * 
     * @param estado estado de verificación de la empresa
     * @return devuelve una lista de empresas que coincidan con el estado de
     *         verificación introducido
     */
    List<Empresa> findByEstadoVerificacion(EstadoVerificacion estado);
}