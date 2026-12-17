package com.remin.propiedad;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.remin.common.error.ApiException;
import com.remin.common.web.PaginaDto;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.OrdenCatalogo;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadCardDto;

@Service
public class CatalogoService {

    private static final int MAX_DESTACADAS_INICIO = 4;
    private static final Sort SORT_RECIENTES = Sort.by(
            Sort.Order.desc("fechaPublicacion"),
            Sort.Order.desc("id"));
    private static final Sort SORT_PRECIO_DESC = Sort.by(
            Sort.Order.desc("precio"),
            Sort.Order.desc("id"));
    private static final Sort SORT_PRECIO_ASC = Sort.by(
            Sort.Order.asc("precio"),
            Sort.Order.desc("id"));

    private final PropiedadRepository propiedadRepo;

    public CatalogoService(PropiedadRepository propiedadRepo) {
        this.propiedadRepo = propiedadRepo;
    }

    @Transactional(readOnly = true)
    public PaginaDto<PropiedadCardDto> buscar(
            Operacion operacion,
            TipoPropiedad tipo,
            EstadoPropiedad estado,
            Moneda moneda,
            Integer cantHabitaciones,
            BigDecimal precioMin,
            BigDecimal precioMax,
            OrdenCatalogo orden,
            int page,
            int size) {
        return buscar(operacion, tipo, estado, moneda, cantHabitaciones, precioMin, precioMax, orden, page, size, true);
    }

    @Transactional(readOnly = true)
    public PaginaDto<PropiedadCardDto> buscar(
            Operacion operacion,
            TipoPropiedad tipo,
            EstadoPropiedad estado,
            Moneda moneda,
            Integer cantHabitaciones,
            BigDecimal precioMin,
            BigDecimal precioMax,
            OrdenCatalogo orden,
            int page,
            int size,
            boolean autenticado) {
        validarFiltros(cantHabitaciones, precioMin, precioMax);

        int pagina = Math.max(0, page);
        int tamanio = size <= 0 ? 16 : Math.min(size, 64);
        OrdenCatalogo ordenEfectivo = orden == null ? OrdenCatalogo.RECIENTES : orden;
        // RF45: usuarios no autenticados solo pueden ver propiedades ACTIVAS
        EstadoPropiedad estadoEfectivo = autenticado ? estado : EstadoPropiedad.ACTIVA;

        Specification<Propiedad> baseSpec = PropiedadSpecs.filtrar(
                operacion, tipo, estadoEfectivo, moneda, cantHabitaciones, precioMin, precioMax);

        if (ordenEfectivo != OrdenCatalogo.RECIENTES) {
            Sort sort = ordenEfectivo == OrdenCatalogo.PRECIO_DESC ? SORT_PRECIO_DESC : SORT_PRECIO_ASC;
            Page<Propiedad> res = propiedadRepo.findAll(baseSpec, PageRequest.of(pagina, tamanio, sort));
            return PaginaDto.de(res, PropiedadCardDto::de);
        }

        // D1: con orden RECIENTES, hasta 4 destacadas más recientes primero y luego el resto sin duplicados
        List<Propiedad> top = propiedadRepo
                .findAll(baseSpec.and(PropiedadSpecs.destacadaTrue()),
                        PageRequest.of(0, MAX_DESTACADAS_INICIO, SORT_RECIENTES))
                .getContent();
        List<Long> topIds = top.stream().map(Propiedad::getId).toList();
        Specification<Propiedad> restoSpec = topIds.isEmpty() ? baseSpec : baseSpec.and(PropiedadSpecs.idNotIn(topIds));

        long totalResto = propiedadRepo.count(restoSpec);
        long total = top.size() + totalResto;
        long offset = (long) pagina * tamanio;

        if (offset >= total) {
            return PaginaDto.de(List.of(), pagina, tamanio, total);
        }

        List<Propiedad> combinada = new ArrayList<>(tamanio);
        if (offset < top.size()) {
            int desde = (int) offset;
            int hasta = Math.min(top.size(), desde + tamanio);
            combinada.addAll(top.subList(desde, hasta));
        }

        int faltan = tamanio - combinada.size();
        if (faltan > 0 && totalResto > 0) {
            long restoOffset = Math.max(0L, offset - top.size());
            List<Propiedad> resto = propiedadRepo
                    .findAll(restoSpec, new OffsetPageRequest(restoOffset, faltan, SORT_RECIENTES))
                    .getContent();
            combinada.addAll(resto);
        }

        List<PropiedadCardDto> cards = combinada.stream().map(PropiedadCardDto::de).toList();
        return PaginaDto.de(cards, pagina, tamanio, total);
    }

    private void validarFiltros(Integer cantHabitaciones, BigDecimal precioMin, BigDecimal precioMax) {
        if (precioMin != null && precioMin.compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.campo("precioMin", "El precio debe ser mayor a 0");
        }
        if (precioMax != null && precioMax.compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.campo("precioMax", "El precio debe ser mayor a 0");
        }
        if (precioMin != null && precioMax != null && precioMin.compareTo(precioMax) >= 0) {
            throw ApiException.campo("precioMin", "El precio mínimo debe ser menor al máximo");
        }
        if (cantHabitaciones != null && (cantHabitaciones < 1 || cantHabitaciones > 5)) {
            throw ApiException.campo("cantHabitaciones", "Debe ser un número entre 1 y 5");
        }
    }

    /** Pageable con offset arbitrario para paginar sin duplicados sobre la lista virtual top ++ resto. */
    private record OffsetPageRequest(long offset, int limit, Sort sort) implements Pageable {
        @Override
        public int getPageNumber() {
            return (int) (offset / limit);
        }

        @Override
        public int getPageSize() {
            return limit;
        }

        @Override
        public long getOffset() {
            return offset;
        }

        @Override
        public Sort getSort() {
            return sort;
        }

        @Override
        public Pageable next() {
            return new OffsetPageRequest(offset + limit, limit, sort);
        }

        @Override
        public Pageable previousOrFirst() {
            return hasPrevious() ? new OffsetPageRequest(Math.max(0, offset - limit), limit, sort) : first();
        }

        @Override
        public Pageable first() {
            return new OffsetPageRequest(0, limit, sort);
        }

        @Override
        public Pageable withPage(int pageNumber) {
            return new OffsetPageRequest((long) pageNumber * limit, limit, sort);
        }

        @Override
        public boolean hasPrevious() {
            return offset > 0;
        }
    }
}
