package com.youcare.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Usuario;
import com.youcare.backend.entity.enums.Rol;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Usuario> findByRol(Rol rol);

    /***
     * Sirve para que el admin vea las cuentas bloqueadas. En Usuario, activo pasa a
     * false al llegar a 3 strikes, y reactivar la cuenta es
     * decisión del admin, así que necesitará listarlas.
     * 
     * @return una lista de ususarios inactivos
     */
    List<Usuario> findByActivoFalse();
}
