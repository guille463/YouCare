package com.youcare.backend.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import com.youcare.backend.entity.EmailToken;
import com.youcare.backend.entity.enums.TipoEmailToken;

public interface EmailTokenRepository extends JpaRepository<EmailToken, Long> {
    /**
     * Método que busca un EmailToken según el el hash asociado
     * 
     * @param hashToken hash del email
     * @return devuelve un EmailToken
     */
    Optional<EmailToken> findByHashToken(String hashToken);

    /**
     * Método para listar los EmailToken según su usuario y fecha cuya fecha de uso
     * sea null
     * 
     * @param usuarioId id del usuario
     * @param tipo      tipo de EmailToken (VERIFICACION, RECUPERACION)
     * @return devuelve la lista de EmailTokens asociados
     */
    List<EmailToken> findByUsuarioIdAndTipoAndFechaUsoIsNull(Long usuarioId, TipoEmailToken tipo);

    /***
     * Método que elimina todos los registros de la BBDD de EmailTokens a partir de
     * la fecha pasada
     * 
     * @param fecha fecha donde se considera que expira el EmailToken
     */
    @Transactional
    void deleteByFechaExpiracionBefore(Instant fecha);
}
