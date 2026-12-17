package com.remin.propiedad;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;

import jakarta.persistence.criteria.Predicate;

public final class PropiedadSpecs {

    private PropiedadSpecs() {
    }

    public static Specification<Propiedad> filtrar(
            Operacion operacion,
            TipoPropiedad tipo,
            EstadoPropiedad estado,
            Moneda moneda,
            Integer cantHabitaciones,
            BigDecimal precioMin,
            BigDecimal precioMax) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (operacion != null) {
                p.add(cb.equal(root.get("operacion"), operacion));
            }
            if (tipo != null) {
                p.add(cb.equal(root.get("tipo"), tipo));
            }
            if (estado != null) {
                p.add(cb.equal(root.get("estado"), estado));
            } else {
                // D2/D6: por defecto se muestran ACTIVA + ARCHIVADA (VENDIDA oculta)
                p.add(root.get("estado").in(EstadoPropiedad.ACTIVA, EstadoPropiedad.ARCHIVADA));
            }
            if (moneda != null) {
                p.add(cb.equal(root.get("moneda"), moneda));
            }
            if (cantHabitaciones != null) {
                p.add(cb.equal(root.get("cantHabitaciones"), cantHabitaciones));
            }
            if (precioMin != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("precio"), precioMin));
            }
            if (precioMax != null) {
                p.add(cb.lessThanOrEqualTo(root.get("precio"), precioMax));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    public static Specification<Propiedad> destacadaTrue() {
        return (root, query, cb) -> cb.isTrue(root.get("destacada"));
    }

    public static Specification<Propiedad> idNotIn(Collection<Long> ids) {
        return (root, query, cb) -> cb.not(root.get("id").in(ids));
    }
}
