package com.youcare.backend.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Reserva;
import com.youcare.backend.entity.enums.EstadoReserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    /**
     * Método para listar resevas asociadas a un cliente (ordenados por fecha de
     * inicio de más reciente a más longevo)
     * 
     * @param clienteId id del cliente
     * @return devuelve todas las resevas asociadas
     */
    List<Reserva> findByClienteIdOrderByFechaInicioDesc(Long clienteId);

    /**
     * Método para listar resevas según el id del cuidador pero ordenados por fecha
     * de inicio de más nuevo a más longevo
     * 
     * @param cuidadorId id del cuidador
     * @return devuelve la lista de reservas asociadas al cuidador
     */
    List<Reserva> findByCuidadorIdOrderByFechaInicioDesc(Long cuidadorId);

    /**
     * Método para listar resevas según el id de la empresa
     * 
     * @param empresaId id de la empresa
     * @return devuelve la lista de resevas asociadas a la empresa
     */
    List<Reserva> findByEmpresaIdOrderByFechaInicioDesc(Long empresaId);

    /**
     * Método para listar reservas según su estado
     * 
     * @param estado estado de la resera
     * @return devuelve una lista de reservas que coincidas con el estado
     *         introducido
     */
    List<Reserva> findByEstado(EstadoReserva estado);

    /**
     * Método que devuelve una reserva según su id e id del cliente
     * 
     * @param id        id de la reserva
     * @param clienteId id del cliente
     * @return devuelve la reserva asociada
     */
    Optional<Reserva> findByIdAndClienteId(Long id, Long clienteId);

    /**
     * Comprueba si un cuidador tiene alguna reserva que se solape con un horario.
     * <p>
     * Dos reservas se solapan si la existente empieza antes de {@code fin} y
     * termina después de {@code inicio}. Que una empiece justo cuando acaba la
     * otra no cuenta como que se solapen.
     *
     * @param cuidadorId id del cuidador
     * @param estados    estados de reserva que ocupan la agenda
     * @param fin        fin del horario que se quiere reservar (va antes que el
     *                   inicio)
     * @param inicio     inicio del horario que se quiere reservar
     * @return {@code true} si hay al menos una reserva que se solapa {@code false}
     *         si no
     */
    boolean existsByCuidadorIdAndEstadoInAndFechaInicioLessThanAndFechaFinGreaterThan(
            Long cuidadorId, Collection<EstadoReserva> estados, Instant fin, Instant inicio);
}