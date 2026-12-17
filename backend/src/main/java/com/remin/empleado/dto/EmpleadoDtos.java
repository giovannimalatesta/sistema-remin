package com.remin.empleado.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.remin.empleado.Empleado;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;
import com.remin.empleado.ModificacionEmpleado;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTOs del módulo empleado/perfil (records). */
public final class EmpleadoDtos {

    private EmpleadoDtos() {
    }

    public static final String LETRAS = "^[\\p{L} ]*$";
    public static final String ALFANUM = "^[A-Za-z0-9]*$";
    public static final String USERNAME = "^[A-Za-z]*$";
    public static final String TELEFONO = "^[0-9+\\- ]*$";

    public record EmpleadoCreateDto(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = LETRAS, message = "El nombre solo puede contener letras") String nombre,
            @NotBlank(message = "El apellido es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = LETRAS, message = "El apellido solo puede contener letras") String apellido,
            @NotNull(message = "Tipo de documento inválido") TipoDocumento tipoDocumento,
            @NotBlank(message = "El documento es obligatorio") @Size(max = 30, message = "Máximo 30 caracteres")
            @Pattern(regexp = ALFANUM, message = "El documento solo puede contener letras y números") String documento,
            @Size(max = 30, message = "Máximo 30 caracteres") @Pattern(regexp = TELEFONO, message = "Teléfono inválido") String telefono,
            @NotBlank(message = "El email es obligatorio") @Size(max = 120, message = "Máximo 120 caracteres")
            @Email(message = "Formato de email inválido") String email,
            @NotBlank(message = "El usuario es obligatorio") @Size(max = 15, message = "Máximo 15 caracteres")
            @Pattern(regexp = USERNAME, message = "El usuario solo puede contener letras") String username,
            @NotBlank(message = "La contraseña debe tener entre 8 y 16 caracteres")
            @Size(min = 8, max = 16, message = "La contraseña debe tener entre 8 y 16 caracteres") String clave,
            Rol rol,
            @Size(max = 500, message = "Máximo 500 caracteres") String descripcionPersonal) {
    }

    public record EmpleadoUpdateDto(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = LETRAS, message = "El nombre solo puede contener letras") String nombre,
            @NotBlank(message = "El apellido es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = LETRAS, message = "El apellido solo puede contener letras") String apellido,
            @NotNull(message = "Tipo de documento inválido") TipoDocumento tipoDocumento,
            @NotBlank(message = "El documento es obligatorio") @Size(max = 30, message = "Máximo 30 caracteres")
            @Pattern(regexp = ALFANUM, message = "El documento solo puede contener letras y números") String documento,
            @Size(max = 30, message = "Máximo 30 caracteres") @Pattern(regexp = TELEFONO, message = "Teléfono inválido") String telefono,
            @NotBlank(message = "El email es obligatorio") @Size(max = 120, message = "Máximo 120 caracteres")
            @Email(message = "Formato de email inválido") String email,
            @NotBlank(message = "El usuario es obligatorio") @Size(max = 15, message = "Máximo 15 caracteres")
            @Pattern(regexp = USERNAME, message = "El usuario solo puede contener letras") String username,
            @NotNull(message = "Rol inválido") Rol rol,
            @Size(max = 500, message = "Máximo 500 caracteres") String descripcionPersonal,
            boolean eliminarFoto) {
    }

    public record PerfilUpdateDto(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = LETRAS, message = "El nombre solo puede contener letras") String nombre,
            @NotBlank(message = "El apellido es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = LETRAS, message = "El apellido solo puede contener letras") String apellido,
            @Size(max = 30, message = "Máximo 30 caracteres") @Pattern(regexp = TELEFONO, message = "Teléfono inválido") String telefono,
            @NotBlank(message = "El email es obligatorio") @Size(max = 120, message = "Máximo 120 caracteres")
            @Email(message = "Formato de email inválido") String email,
            @Size(max = 500, message = "Máximo 500 caracteres") String descripcionPersonal,
            boolean eliminarFoto) {
    }

    public record CambioClaveDto(
            @NotBlank(message = "Debe ingresar la contraseña actual") String claveActual,
            @NotBlank(message = "La contraseña debe tener entre 8 y 16 caracteres")
            @Size(min = 8, max = 16, message = "La contraseña debe tener entre 8 y 16 caracteres") String claveNueva,
            @NotBlank(message = "Debe confirmar la contraseña") String confirmacion) {
    }

    public record CambioEstadoDto(@NotNull(message = "Estado inválido") EstadoEmpleado estado) {
    }

    public record UsuarioDto(Long id, String nombre, String apellido, String username, String email, Rol rol,
            String fotoPerfil) {
        public static UsuarioDto de(Empleado e) {
            return new UsuarioDto(e.getId(), e.getNombre(), e.getApellido(), e.getUsername(), e.getEmail(), e.getRol(),
                    e.getFotoPerfil());
        }
    }

    public record EmpleadoResumenDto(Long id, String nombre, String apellido, String email, String username, Rol rol,
            EstadoEmpleado estado, String fotoPerfil) {
        public static EmpleadoResumenDto de(Empleado e) {
            return new EmpleadoResumenDto(e.getId(), e.getNombre(), e.getApellido(), e.getEmail(), e.getUsername(),
                    e.getRol(), e.getEstado(), e.getFotoPerfil());
        }
    }

    public record EmpleadoDetalleDto(Long id, String nombre, String apellido, TipoDocumento tipoDocumento,
            String documento, String telefono, String email, String username, Rol rol, EstadoEmpleado estado,
            LocalDate fechaIngreso, String descripcionPersonal, String fotoPerfil) {
        public static EmpleadoDetalleDto de(Empleado e) {
            return new EmpleadoDetalleDto(e.getId(), e.getNombre(), e.getApellido(), e.getTipoDocumento(),
                    e.getDocumento(), e.getTelefono(), e.getEmail(), e.getUsername(), e.getRol(), e.getEstado(),
                    e.getFechaIngreso(), e.getDescripcionPersonal(), e.getFotoPerfil());
        }
    }

    public record EmpleadoRespuesta(String mensaje, EmpleadoDetalleDto empleado, String correoSimulado) {
    }

    public record ModificacionEmpleadoDto(Long id, LocalDate fecha, LocalTime hora, String gerente, String detalle) {
        public static ModificacionEmpleadoDto de(ModificacionEmpleado m) {
            return new ModificacionEmpleadoDto(m.getId(), m.getFecha(), m.getHora(), m.getGerente().getUsername(),
                    m.getDescripcionCambio());
        }
    }
}
