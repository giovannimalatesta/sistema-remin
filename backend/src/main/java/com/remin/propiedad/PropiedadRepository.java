package com.remin.propiedad;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PropiedadRepository extends JpaRepository<Propiedad, Long>, JpaSpecificationExecutor<Propiedad> {

    @EntityGraph(attributePaths = {"imagenes", "empleado"})
    Optional<Propiedad> findWithDetalleById(Long id);
}
