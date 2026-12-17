package com.remin.propiedad;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModificacionPropiedadRepository extends JpaRepository<ModificacionPropiedad, Long> {

    @EntityGraph(attributePaths = "empleado")
    List<ModificacionPropiedad> findByPropiedadIdOrderByFechaDescHoraDescIdDesc(Long propiedadId);
}
