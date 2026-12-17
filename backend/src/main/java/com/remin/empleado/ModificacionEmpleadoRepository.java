package com.remin.empleado;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModificacionEmpleadoRepository extends JpaRepository<ModificacionEmpleado, Long> {

    @EntityGraph(attributePaths = "gerente")
    List<ModificacionEmpleado> findByTrabajadorIdOrderByFechaDescHoraDescIdDesc(Long trabajadorId);
}
