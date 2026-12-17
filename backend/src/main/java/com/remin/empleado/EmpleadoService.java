package com.remin.empleado;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.DiffBuilder;
import com.remin.common.TxUtils;
import com.remin.common.error.ApiException;
import com.remin.common.mail.MailSimulado;
import com.remin.common.web.PaginaDto;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.dto.EmpleadoDtos.CambioClaveDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoCreateDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoDetalleDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoRespuesta;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoResumenDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoUpdateDto;
import com.remin.empleado.dto.EmpleadoDtos.ModificacionEmpleadoDto;
import com.remin.empleado.dto.EmpleadoDtos.PerfilUpdateDto;
import com.remin.storage.StorageService;

@Service
public class EmpleadoService {

    private static final Sort ORDEN_EMPLEADOS = Sort.by(
            Sort.Order.asc("estado"),
            Sort.Order.asc("apellido"),
            Sort.Order.asc("nombre"));

    private final EmpleadoRepository empleadoRepo;
    private final ModificacionEmpleadoRepository modRepo;
    private final PasswordEncoder passwordEncoder;
    private final StorageService storage;
    private final MailSimulado mailSimulado;
    private final Clock clock;

    public EmpleadoService(
            EmpleadoRepository empleadoRepo,
            ModificacionEmpleadoRepository modRepo,
            PasswordEncoder passwordEncoder,
            StorageService storage,
            MailSimulado mailSimulado,
            Clock clock) {
        this.empleadoRepo = empleadoRepo;
        this.modRepo = modRepo;
        this.passwordEncoder = passwordEncoder;
        this.storage = storage;
        this.mailSimulado = mailSimulado;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PaginaDto<EmpleadoResumenDto> listar(String nombre, String apellido, String email, String username,
            int page, int size) {
        int pagina = Math.max(0, page);
        int tamanio = size <= 0 ? 20 : Math.min(size, 100);
        Page<Empleado> res = empleadoRepo.findAll(
                EmpleadoSpecs.filtrar(nombre, apellido, email, username),
                PageRequest.of(pagina, tamanio, ORDEN_EMPLEADOS));
        return PaginaDto.de(res, EmpleadoResumenDto::de);
    }

    @Transactional(readOnly = true)
    public EmpleadoDetalleDto obtener(Long id) {
        return EmpleadoDetalleDto.de(buscarOError(id));
    }

    @Transactional
    public EmpleadoRespuesta crear(EmpleadoCreateDto dto, MultipartFile foto) {
        String documento = dto.documento().trim();
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        String username = dto.username().trim().toLowerCase(Locale.ROOT);

        Map<String, String> conflictos = new LinkedHashMap<>();
        if (empleadoRepo.existsByDocumento(documento)) {
            conflictos.put("documento", "Ya existe un empleado con ese documento");
        }
        if (empleadoRepo.existsByEmail(email)) {
            conflictos.put("email", "Ya existe un empleado con ese email");
        }
        if (empleadoRepo.existsByUsername(username)) {
            conflictos.put("username", "El nombre de usuario ya está en uso");
        }
        if (!conflictos.isEmpty()) {
            throw ApiException.conflict(conflictos);
        }

        Empleado e = new Empleado();
        e.setNombre(dto.nombre().trim());
        e.setApellido(dto.apellido().trim());
        e.setTipoDocumento(dto.tipoDocumento());
        e.setDocumento(documento);
        e.setTelefono(normalizarOpcional(dto.telefono()));
        e.setEmail(email);
        e.setUsername(username);
        e.setClave(passwordEncoder.encode(dto.clave()));
        e.setRol(dto.rol() == null ? Rol.EMPLEADO : dto.rol());
        e.setEstado(EstadoEmpleado.ACTIVO);
        e.setFechaIngreso(LocalDate.now(clock));
        e.setDescripcionPersonal(normalizarOpcional(dto.descripcionPersonal()));

        if (foto != null && !foto.isEmpty()) {
            String claveFoto = storage.guardar(foto, "perfiles");
            TxUtils.siRollback(() -> storage.eliminar(claveFoto));
            e.setFotoPerfil(claveFoto);
        }

        Empleado guardado = empleadoRepo.save(e);
        return new EmpleadoRespuesta("Empleado registrado correctamente", EmpleadoDetalleDto.de(guardado), null);
    }

    @Transactional
    public EmpleadoRespuesta actualizar(Long id, EmpleadoUpdateDto dto, MultipartFile foto, Long idGerente) {
        Empleado emp = buscarOError(id);
        if (id.equals(idGerente) && dto.rol() != Rol.GERENTE) {
            throw ApiException.campo("rol", "No puede quitarse a sí mismo el rol de gerente");
        }

        String documento = dto.documento().trim();
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        String username = dto.username().trim().toLowerCase(Locale.ROOT);

        Map<String, String> conflictos = new LinkedHashMap<>();
        if (empleadoRepo.existsByDocumentoAndIdNot(documento, id)) {
            conflictos.put("documento", "Ya existe un empleado con ese documento");
        }
        if (empleadoRepo.existsByEmailAndIdNot(email, id)) {
            conflictos.put("email", "Ya existe un empleado con ese email");
        }
        if (empleadoRepo.existsByUsernameAndIdNot(username, id)) {
            conflictos.put("username", "El nombre de usuario ya está en uso");
        }
        if (!conflictos.isEmpty()) {
            throw ApiException.conflict(conflictos);
        }

        String nombre = dto.nombre().trim();
        String apellido = dto.apellido().trim();
        String telefono = normalizarOpcional(dto.telefono());
        String descripcion = normalizarOpcional(dto.descripcionPersonal());

        DiffBuilder diff = new DiffBuilder()
                .campo("nombre", emp.getNombre(), nombre)
                .campo("apellido", emp.getApellido(), apellido)
                .campo("tipoDocumento", emp.getTipoDocumento(), dto.tipoDocumento())
                .campo("documento", emp.getDocumento(), documento)
                .campo("telefono", emp.getTelefono(), telefono)
                .campo("email", emp.getEmail(), email)
                .campo("username", emp.getUsername(), username)
                .campo("rol", emp.getRol(), dto.rol())
                .campo("descripcionPersonal", emp.getDescripcionPersonal(), descripcion);

        String fotoAnterior = emp.getFotoPerfil();
        boolean tieneNuevaFoto = foto != null && !foto.isEmpty();
        boolean eliminaFoto = !tieneNuevaFoto && dto.eliminarFoto() && fotoAnterior != null;

        if (tieneNuevaFoto) {
            diff.texto("fotoPerfil: actualizada");
        } else if (eliminaFoto) {
            diff.texto("fotoPerfil: eliminada");
        }

        if (diff.vacio()) {
            throw ApiException.badRequest("No se detectaron cambios");
        }

        if (tieneNuevaFoto) {
            String nuevaClave = storage.guardar(foto, "perfiles");
            TxUtils.siRollback(() -> storage.eliminar(nuevaClave));
            emp.setFotoPerfil(nuevaClave);
            if (fotoAnterior != null) {
                TxUtils.despuesDeCommit(() -> storage.eliminar(fotoAnterior));
            }
        } else if (eliminaFoto) {
            emp.setFotoPerfil(null);
            TxUtils.despuesDeCommit(() -> storage.eliminar(fotoAnterior));
        }

        emp.setNombre(nombre);
        emp.setApellido(apellido);
        emp.setTipoDocumento(dto.tipoDocumento());
        emp.setDocumento(documento);
        emp.setTelefono(telefono);
        emp.setEmail(email);
        emp.setUsername(username);
        emp.setRol(dto.rol());
        emp.setDescripcionPersonal(descripcion);
        empleadoRepo.save(emp);

        Empleado gerente = empleadoRepo.getReferenceById(idGerente);
        modRepo.save(new ModificacionEmpleado(
                gerente, emp, LocalDate.now(clock), LocalTime.now(clock), diff.construir()));

        return new EmpleadoRespuesta(
                "Los datos del empleado han sido actualizados correctamente",
                EmpleadoDetalleDto.de(emp),
                null);
    }

    @Transactional
    public EmpleadoRespuesta cambiarEstado(Long id, EstadoEmpleado nuevoEstado, Long idGerente) {
        Empleado emp = buscarOError(id);
        if (id.equals(idGerente) && nuevoEstado == EstadoEmpleado.INACTIVO) {
            throw ApiException.badRequest("No puede desactivar su propio usuario");
        }
        if (emp.getEstado() == nuevoEstado) {
            throw ApiException.badRequest("No se detectaron cambios");
        }

        EstadoEmpleado anterior = emp.getEstado();
        emp.setEstado(nuevoEstado);
        empleadoRepo.save(emp);

        Empleado gerente = empleadoRepo.getReferenceById(idGerente);
        String detalle = "estado: '" + anterior + "' → '" + nuevoEstado + "'";
        modRepo.save(new ModificacionEmpleado(
                gerente, emp, LocalDate.now(clock), LocalTime.now(clock), detalle));

        String correoSimulado = null;
        if (nuevoEstado == EstadoEmpleado.ACTIVO) {
            mailSimulado.enviarRestablecimientoClave(emp.getEmail(), emp.getUsername());
            correoSimulado = emp.getEmail();
        }

        return new EmpleadoRespuesta(
                "El estado del empleado ha sido actualizado",
                EmpleadoDetalleDto.de(emp),
                correoSimulado);
    }

    @Transactional(readOnly = true)
    public List<ModificacionEmpleadoDto> historial(Long id) {
        buscarOError(id);
        return modRepo.findByTrabajadorIdOrderByFechaDescHoraDescIdDesc(id)
                .stream()
                .map(ModificacionEmpleadoDto::de)
                .toList();
    }

    @Transactional
    public EmpleadoRespuesta actualizarPerfil(Long idUsuario, PerfilUpdateDto dto, MultipartFile foto) {
        Empleado emp = buscarOError(idUsuario);
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        if (empleadoRepo.existsByEmailAndIdNot(email, idUsuario)) {
            throw ApiException.conflict(Map.of("email", "Ya existe un empleado con ese email"));
        }

        String fotoAnterior = emp.getFotoPerfil();
        if (foto != null && !foto.isEmpty()) {
            String nuevaClave = storage.guardar(foto, "perfiles");
            TxUtils.siRollback(() -> storage.eliminar(nuevaClave));
            emp.setFotoPerfil(nuevaClave);
            if (fotoAnterior != null) {
                TxUtils.despuesDeCommit(() -> storage.eliminar(fotoAnterior));
            }
        } else if (dto.eliminarFoto() && fotoAnterior != null) {
            emp.setFotoPerfil(null);
            TxUtils.despuesDeCommit(() -> storage.eliminar(fotoAnterior));
        }

        emp.setNombre(dto.nombre().trim());
        emp.setApellido(dto.apellido().trim());
        emp.setTelefono(normalizarOpcional(dto.telefono()));
        emp.setEmail(email);
        emp.setDescripcionPersonal(normalizarOpcional(dto.descripcionPersonal()));
        empleadoRepo.save(emp);

        return new EmpleadoRespuesta(
                "Sus datos han sido actualizados correctamente",
                EmpleadoDetalleDto.de(emp),
                null);
    }

    @Transactional
    public String cambiarClave(Long idUsuario, CambioClaveDto dto) {
        Empleado emp = buscarOError(idUsuario);
        if (!passwordEncoder.matches(dto.claveActual(), emp.getClave())) {
            throw ApiException.campo("claveActual", "La contraseña actual es incorrecta");
        }
        if (!dto.claveNueva().equals(dto.confirmacion())) {
            throw ApiException.campo("confirmacion", "Las contraseñas no coinciden");
        }
        if (passwordEncoder.matches(dto.claveNueva(), emp.getClave())) {
            throw ApiException.campo("claveNueva", "La nueva contraseña debe ser distinta a la actual");
        }
        emp.setClave(passwordEncoder.encode(dto.claveNueva()));
        empleadoRepo.save(emp);
        return "Contraseña actualizada correctamente";
    }

    private Empleado buscarOError(Long id) {
        return empleadoRepo.findById(id).orElseThrow(() -> ApiException.notFound("El empleado no existe"));
    }

    private static String normalizarOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String t = valor.trim();
        return t.isEmpty() ? null : t;
    }
}
