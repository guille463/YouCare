package com.youcare.backend.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import com.youcare.backend.entity.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    /**
     * Busca y recupera un {@link RefreshToken} a partir de su valor hash.
     *
     * <p>
     * Si existe más de un registro con el mismo hash en la base de datos, se
     * lanzará una excepción
     * {@link org.springframework.dao.IncorrectResultSizeDataAccessException}.
     * </p>
     *
     * @param hashToken Cadena con el hash del token de refresco a buscar.
     * @return El refreshTocken encontrado
     */
    Optional<RefreshToken> findByHashToken(String hashToken);

    /**
     * Lista los refresh token según el id del usuario y la donde la fecha de
     * revocación sea null
     * 
     * @param usuarioId id del usuario
     * @return devuelve la lista de refreshtokens
     */
    List<RefreshToken> findByUsuarioIdAndFechaRevocacionIsNull(Long usuarioId);

    /**
     * Elimina todos los registros de la BBDD donde la fecha de expiración sea
     * anterior al instante
     * indicado.
     *
     * @param fecha fecha de referencia para considerar un registro como expirado.
     */
    @Transactional
    void deleteByFechaExpiracionBefore(Instant fecha);
}
