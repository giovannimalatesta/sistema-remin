package com.remin.empleado;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long>, JpaSpecificationExecutor<Empleado> {

    Optional<Empleado> findByUsername(String username);

    Optional<Empleado> findByEmail(String email);

    boolean existsByDocumento(String documento);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByDocumentoAndIdNot(String documento, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByUsernameAndIdNot(String username, Long id);
}
