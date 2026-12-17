package com.remin.auth;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.security.UsuarioAutenticado;
import com.remin.common.web.DtoValidator;
import com.remin.common.web.MensajeDto;
import com.remin.empleado.EmpleadoService;
import com.remin.empleado.dto.EmpleadoDtos.CambioClaveDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoDetalleDto;
import com.remin.empleado.dto.EmpleadoDtos.EmpleadoRespuesta;
import com.remin.empleado.dto.EmpleadoDtos.PerfilUpdateDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final EmpleadoService empleadoService;
    private final DtoValidator dtoValidator;

    public PerfilController(EmpleadoService empleadoService, DtoValidator dtoValidator) {
        this.empleadoService = empleadoService;
        this.dtoValidator = dtoValidator;
    }

    @GetMapping
    public EmpleadoDetalleDto miPerfil(@AuthenticationPrincipal UsuarioAutenticado auth) {
        return empleadoService.obtener(auth.id());
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EmpleadoRespuesta actualizarPerfil(
            @RequestPart("datos") String datosJson,
            @RequestPart(value = "foto", required = false) MultipartFile foto,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        PerfilUpdateDto dto = dtoValidator.leerYValidar(datosJson, PerfilUpdateDto.class);
        return empleadoService.actualizarPerfil(auth.id(), dto, foto);
    }

    @PutMapping("/clave")
    public MensajeDto cambiarClave(
            @Valid @RequestBody CambioClaveDto dto,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        return new MensajeDto(empleadoService.cambiarClave(auth.id(), dto));
    }
}
