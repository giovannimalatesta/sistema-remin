package com.remin.empleado;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public final class EmpleadoSpecs {

    private EmpleadoSpecs() {
    }

    public static Specification<Empleado> filtrar(String nombre, String apellido, String email, String username) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            agregarLike(p, cb, root.get("nombre"), nombre);
            agregarLike(p, cb, root.get("apellido"), apellido);
            agregarLike(p, cb, root.get("email"), email);
            agregarLike(p, cb, root.get("username"), username);
            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    private static void agregarLike(List<Predicate> lista, jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.Path<String> campo, String valor) {
        if (valor != null && !valor.isBlank()) {
            lista.add(cb.like(cb.lower(campo), "%" + valor.trim().toLowerCase(Locale.ROOT) + "%"));
        }
    }
}
