package com.youcare.backend.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Pago;
import com.youcare.backend.entity.enums.EstadoPago;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    /**
     * Método para buscar listar pagos según el id de la reseva
     * 
     * @param reservaId id de la reserva
     * @return devuelve la lista de pagos
     */
    List<Pago> findByReservaId(Long reservaId);

    /**
     * Método que comprueba si una reserva contienen pagos con los estados pasados
     * como parámetros
     * 
     * @param reservaId id de la reserva
     * @param estados   estados que queremos comprobar del pago si la reserva tiene
     * @return devuelve {@code true} si tiene alguno de esos estados introducidos,
     *         {@code false} si no
     */
    boolean existsByReservaIdAndEstadoIn(Long reservaId, Collection<EstadoPago> estados);

    /**
     * Método que devuelve un pago según su id de referencia
     * 
     * @param idReferenciaPago id de referencia del pago
     * @return devuelve el pago asociado
     */
    Optional<Pago> findByIdReferenciaPago(String idReferenciaPago);
}