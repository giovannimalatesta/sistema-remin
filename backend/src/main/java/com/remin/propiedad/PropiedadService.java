package com.remin.propiedad;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.DiffBuilder;
import com.remin.common.TxUtils;
import com.remin.common.error.ApiException;
import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.dto.PropiedadDtos.HistorialPropiedadDto;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadCreateDto;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadDetalleDto;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadRespuesta;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadUpdateDto;
import com.remin.storage.StorageService;

@Service
public class PropiedadService {

    public static final int MAX_FOTOS = 20;

    private final PropiedadRepository propiedadRepo;
    private final ModificacionPropiedadRepository modRepo;
    private final EmpleadoRepository empleadoRepo;
    private final StorageService storage;
    private final Clock clock;

    public PropiedadService(
            PropiedadRepository propiedadRepo,
            ModificacionPropiedadRepository modRepo,
            EmpleadoRepository empleadoRepo,
            StorageService storage,
            Clock clock) {
        this.propiedadRepo = propiedadRepo;
        this.modRepo = modRepo;
        this.empleadoRepo = empleadoRepo;
        this.storage = storage;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PropiedadDetalleDto obtener(Long id) {
        return obtener(id, true);
    }

    @Transactional(readOnly = true)
    public PropiedadDetalleDto obtener(Long id, boolean autenticado) {
        Propiedad p = propiedadRepo.findWithDetalleById(id)
                .orElseThrow(() -> ApiException.notFound("La propiedad no existe"));
        // RF46: usuarios no autenticados solo acceden al detalle de propiedades ACTIVAS
        if (!autenticado && p.getEstado() != EstadoPropiedad.ACTIVA) {
            throw ApiException.notFound("La propiedad no existe");
        }
        return PropiedadDetalleDto.de(p);
    }

    @Transactional(readOnly = true)
    public List<HistorialPropiedadDto> historial(Long id) {
        if (!propiedadRepo.existsById(id)) {
            throw ApiException.notFound("La propiedad no existe");
        }
        return modRepo.findByPropiedadIdOrderByFechaDescHoraDescIdDesc(id)
                .stream()
                .map(HistorialPropiedadDto::de)
                .toList();
    }

    @Transactional
    public PropiedadRespuesta crear(PropiedadCreateDto dto, List<MultipartFile> fotos,
            Integer indicePrincipalParam, Long idEmpleado) {
        if (dto.estado() == EstadoPropiedad.VENDIDA) {
            throw ApiException.campo("estado", "Estado inválido");
        }

        List<MultipartFile> validas = filtrarNoVacias(fotos);
        if (validas.size() > MAX_FOTOS) {
            throw ApiException.campo("fotos", "Máximo 20 fotos por propiedad");
        }

        Empleado creador = empleadoRepo.findById(idEmpleado)
                .orElseThrow(() -> ApiException.unauthorized("Debe iniciar sesión"));

        Propiedad p = new Propiedad();
        p.setTipo(dto.tipo());
        p.setDireccion(dto.direccion().trim());
        p.setCantHabitaciones(dto.cantHabitaciones());
        p.setCantCocheras(dto.cantCocheras());
        p.setDescripcion(dto.descripcion().trim());
        p.setMoneda(dto.moneda());
        p.setPrecio(dto.precio());
        p.setOperacion(dto.operacion());
        p.setEstado(dto.estado());
        p.setDestacada(dto.destacada());
        p.setFechaPublicacion(LocalDate.now(clock));
        p.setEmpleado(creador);

        int indicePrincipal = indicePrincipalParam != null
                ? indicePrincipalParam
                : (dto.indicePrincipal() != null ? dto.indicePrincipal() : 0);
        if (indicePrincipal < 0 || indicePrincipal >= validas.size()) {
            indicePrincipal = 0;
        }

        for (int i = 0; i < validas.size(); i++) {
            String clave = storage.guardar(validas.get(i), "propiedades");
            TxUtils.siRollback(() -> storage.eliminar(clave));
            p.agregarImagen(new Imagen(clave, i == indicePrincipal));
        }

        Propiedad guardada = propiedadRepo.save(p);
        // D5: el alta no genera registro en historial
        return new PropiedadRespuesta("Propiedad añadida con éxito", PropiedadDetalleDto.de(guardada));
    }

    @Transactional
    public PropiedadRespuesta actualizar(Long id, PropiedadUpdateDto dto, List<MultipartFile> nuevasFotos,
            Long idEmpleado) {
        Propiedad p = propiedadRepo.findWithDetalleById(id)
                .orElseThrow(() -> ApiException.notFound("La propiedad no existe"));

        boolean estadoCambio = p.getEstado() != dto.estado();
        String motivo = dto.motivo() == null ? "" : dto.motivo().trim();
        if (estadoCambio && motivo.isEmpty()) {
            throw ApiException.campo("motivo", "Debe indicar el motivo del cambio de estado");
        }

        Set<Long> eliminarIds = dto.imagenesEliminar() == null ? Set.of() : new HashSet<>(dto.imagenesEliminar());
        List<Imagen> aEliminar = p.getImagenes().stream()
                .filter(img -> eliminarIds.contains(img.getId()))
                .toList();
        List<MultipartFile> fotosSubidas = filtrarNoVacias(nuevasFotos);

        int totalFinal = p.getImagenes().size() - aEliminar.size() + fotosSubidas.size();
        if (totalFinal > MAX_FOTOS) {
            throw ApiException.campo("fotos", "Máximo 20 fotos por propiedad");
        }

        String direccion = dto.direccion().trim();
        String descripcion = dto.descripcion().trim();
        String principalAntes = p.getFotoPrincipal();

        DiffBuilder diff = new DiffBuilder()
                .campo("tipo", p.getTipo(), dto.tipo())
                .campo("direccion", p.getDireccion(), direccion)
                .campo("cantHabitaciones", p.getCantHabitaciones(), dto.cantHabitaciones())
                .campo("cantCocheras", p.getCantCocheras(), dto.cantCocheras())
                .campo("descripcion", p.getDescripcion(), descripcion)
                .campo("moneda", p.getMoneda(), dto.moneda())
                .campo("precio", p.getPrecio(), dto.precio())
                .campo("operacion", p.getOperacion(), dto.operacion())
                .campo("destacada", p.isDestacada(), dto.destacada());

        if (estadoCambio) {
            diff.texto("estado: '" + p.getEstado() + "' → '" + dto.estado() + "' (motivo: " + motivo + ")");
        }

        // Guardar nuevas fotos (se limpian si rollback)
        List<Imagen> nuevasImagenes = new ArrayList<>();
        for (MultipartFile f : fotosSubidas) {
            String clave = storage.guardar(f, "propiedades");
            TxUtils.siRollback(() -> storage.eliminar(clave));
            nuevasImagenes.add(new Imagen(clave, false));
        }

        // Aplicar cambios de fotos en memoria para calcular nueva principal
        List<String> clavesEliminar = aEliminar.stream().map(Imagen::getRutaImagen).toList();
        p.getImagenes().removeAll(aEliminar);
        for (Imagen nueva : nuevasImagenes) {
            p.agregarImagen(nueva);
        }

        recalcularPrincipal(p, nuevasImagenes, dto.imagenPrincipalId(), dto.indicePrincipalNueva());
        String principalDespues = p.getFotoPrincipal();
        boolean principalCambio = !Objects.equals(principalAntes, principalDespues);

        String resumenFotos = construirResumenFotos(nuevasImagenes.size(), aEliminar.size(), principalCambio);
        if (!resumenFotos.isEmpty()) {
            diff.texto(resumenFotos);
        }

        if (diff.vacio()) {
            throw ApiException.badRequest("No se detectaron cambios");
        }

        p.setTipo(dto.tipo());
        p.setDireccion(direccion);
        p.setCantHabitaciones(dto.cantHabitaciones());
        p.setCantCocheras(dto.cantCocheras());
        p.setDescripcion(descripcion);
        p.setMoneda(dto.moneda());
        p.setPrecio(dto.precio());
        p.setOperacion(dto.operacion());
        p.setEstado(dto.estado());
        p.setDestacada(dto.destacada());

        Propiedad guardada = propiedadRepo.save(p);

        Empleado editor = empleadoRepo.getReferenceById(idEmpleado);
        modRepo.save(new ModificacionPropiedad(
                guardada, editor, LocalDate.now(clock), LocalTime.now(clock), diff.construir()));

        if (!clavesEliminar.isEmpty()) {
            TxUtils.despuesDeCommit(() -> clavesEliminar.forEach(storage::eliminar));
        }

        return new PropiedadRespuesta("Los datos han sido modificados exitosamente", PropiedadDetalleDto.de(guardada));
    }

    private void recalcularPrincipal(Propiedad p, List<Imagen> nuevas, Long imagenPrincipalId, Integer indicePrincipalNueva) {
        List<Imagen> todas = p.getImagenes();
        if (todas.isEmpty()) {
            return;
        }
        Imagen elegida = null;
        if (indicePrincipalNueva != null && indicePrincipalNueva >= 0 && indicePrincipalNueva < nuevas.size()) {
            elegida = nuevas.get(indicePrincipalNueva);
        } else if (imagenPrincipalId != null) {
            elegida = todas.stream()
                    .filter(img -> imagenPrincipalId.equals(img.getId()))
                    .findFirst()
                    .orElse(null);
        }
        if (elegida == null) {
            elegida = todas.stream().filter(Imagen::isEsPrincipal).findFirst().orElse(todas.get(0));
        }
        for (Imagen img : todas) {
            img.setEsPrincipal(img == elegida);
        }
    }

    private static String construirResumenFotos(int agregadas, int eliminadas, boolean principalCambio) {
        List<String> segmentos = new ArrayList<>();
        List<String> ops = new ArrayList<>();
        if (agregadas > 0) {
            ops.add("+" + agregadas + " agregadas");
        }
        if (eliminadas > 0) {
            ops.add("-" + eliminadas + " eliminadas");
        }
        if (!ops.isEmpty()) {
            segmentos.add("fotos: " + String.join(", ", ops));
        }
        if (principalCambio) {
            segmentos.add("principal cambiada");
        }
        return String.join("; ", segmentos);
    }

    private static List<MultipartFile> filtrarNoVacias(List<MultipartFile> fotos) {
        if (fotos == null || fotos.isEmpty()) {
            return List.of();
        }
        return fotos.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }
}
