package com.remin.empleado;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.security.UsuarioAutenticado;
import com.remin.common.web.DtoValidator;
import com.remin.common.web.PaginaDto;
import com.remin.empleado.dto.EmpleadoDtos.CambioEstadoDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoCreateDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoDetalleDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoRespuesta;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoResumenDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoUpdateDto;
import com.remin.empleado.dto.EmpleadoDtos.ModificacionEmpleadoDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final EmpleadoService service;
    private final DtoValidator dtoValidator;

    public EmpleadoController(EmpleadoService service, DtoValidator dtoValidator) {
        this.service = service;
        this.dtoValidator = dtoValidator;
    }

    @GetMapping
    public PaginaDto<EmpleadoResumenDto> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.listar(nombre, apellido, email, username, page, size);
    }

    @GetMapping("/{id}")
    public EmpleadoDetalleDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmpleadoRespuesta> crear(
            @RequestPart("datos") String datosJson,
            @RequestPart(value = "foto", required = false) MultipartFile foto) {
        EmpleadoCreateDto dto = dtoValidator.leerYValidar(datosJson, EmpleadoCreateDto.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto, foto));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EmpleadoRespuesta actualizar(
            @PathVariable Long id,
            @RequestPart("datos") String datosJson,
            @RequestPart(value = "foto", required = false) MultipartFile foto,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        EmpleadoUpdateDto dto = dtoValidator.leerYValidar(datosJson, EmpleadoUpdateDto.class);
        return service.actualizar(id, dto, foto, auth.id());
    }

    @PatchMapping("/{id}/estado")
    public EmpleadoRespuesta cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambioEstadoDto dto,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        return service.cambiarEstado(id, dto.estado(), auth.id());
    }

    @GetMapping("/{id}/historial")
    public List<ModificacionEmpleadoDto> historial(@PathVariable Long id) {
        return service.historial(id);
    }
}
