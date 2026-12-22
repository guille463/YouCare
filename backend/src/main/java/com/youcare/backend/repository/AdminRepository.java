package com.youcare.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.youcare.backend.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    /**
     * Solo necesitamos conocer el departamento del administrador
     * 
     * @param departamento departamento del administrador
     * @return devuelve una lista de admins según su departamento introducido
     */
    List<Admin> findByDepartamento(String departamento);
}
