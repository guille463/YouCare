package com.youcare.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.youcare.backend.entity.Resenia;

public interface ReseniaRepository extends JpaRepository<Resenia, Long> {
    /**
     * Método que lista las reseñas según el id del receptor (cuidador o empresa)
     * ordenado por fecha de creación descendente
     * 
     * @param receptorId id del receptor
     * @return devuelve la lista de reseñas asociadas a esa empresa o cuidador
     */
    List<Resenia> findByReceptorIdOrderByFechaCreacionDesc(Long receptorId);

    /**
     * Método para listar reseñas según el autor que ha emitido esa reseña
     * 
     * @param autorId id del autor
     * @return devuelve las reseñas emitidas por ese autor
     */
    List<Resenia> findByAutorId(Long autorId);

    /**
     * Método para buscar una reseña en concreto según la id del autor e id de la
     * empresa o cuidador
     * 
     * @param autorId    id del autor
     * @param receptorId id del receptor
     * @return devuelve la reseña buscada
     */
    Optional<Resenia> findByAutorIdAndReceptorId(Long autorId, Long receptorId);

    /**
     * Método para contar las reseñas que posee un cuidador o empresa
     * 
     * @param receptorId id del cuidador o empresa
     * @return devuelve la cantidad de reseñas
     */
    long countByReceptorId(Long receptorId);

    /**
     * Método que devuelve la media calculada de las puntuaciones de las reseñas
     * asociadas a un cuidador o empresa
     * 
     * @param receptorId id del cuidador o la empresa
     * @return devuelve el cálculo medio de las puntuaciones de las reseñas
     *         asociadas, pero en caso de que no tenga devuelve null
     */
    @Query("select avg(r.puntuacion) from Resenia r where r.receptor.id = :receptorId")
    Double mediaDeReseniasDeReceptor(@Param("receptorId") Long receptorId);
}
