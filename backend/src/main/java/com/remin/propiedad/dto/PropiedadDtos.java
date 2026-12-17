package com.remin.propiedad.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.remin.propiedad.Imagen;
import com.remin.propiedad.ModificacionPropiedad;
import com.remin.propiedad.Propiedad;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class PropiedadDtos {

    private PropiedadDtos() {
    }

    public static final String DIRECCION = "^[\\p{L}0-9 .,º°\\-/]*$";

    public record PropiedadCreateDto(
            @NotNull(message = "Debe seleccionar el tipo") TipoPropiedad tipo,
            @NotBlank(message = "La dirección es obligatoria") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = DIRECCION, message = "La dirección contiene caracteres inválidos") String direccion,
            @NotNull(message = "Debe ser un número entre 1 y 5")
            @Min(value = 1, message = "Debe ser un número entre 1 y 5")
            @Max(value = 5, message = "Debe ser un número entre 1 y 5") Integer cantHabitaciones,
            @NotNull(message = "Debe ser un número entre 0 y 5")
            @Min(value = 0, message = "Debe ser un número entre 0 y 5")
            @Max(value = 5, message = "Debe ser un número entre 0 y 5") Integer cantCocheras,
            @NotBlank(message = "La descripción es obligatoria")
            @Size(max = 500, message = "Máximo 500 caracteres") String descripcion,
            @NotNull(message = "Debe seleccionar la moneda") Moneda moneda,
            @NotNull(message = "El precio debe ser mayor a 0")
            @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
            @DecimalMax(value = "999999999999.99", message = "El precio supera el máximo permitido")
            @Digits(integer = 12, fraction = 2, message = "El precio debe tener como máximo 2 decimales") BigDecimal precio,
            @NotNull(message = "Debe seleccionar la operación") Operacion operacion,
            @NotNull(message = "Estado inválido") EstadoPropiedad estado,
            boolean destacada,
            Integer indicePrincipal) {
    }

    public record PropiedadUpdateDto(
            @NotNull(message = "Debe seleccionar el tipo") TipoPropiedad tipo,
            @NotBlank(message = "La dirección es obligatoria") @Size(max = 50, message = "Máximo 50 caracteres")
            @Pattern(regexp = DIRECCION, message = "La dirección contiene caracteres inválidos") String direccion,
            @NotNull(message = "Debe ser un número entre 1 y 5")
            @Min(value = 1, message = "Debe ser un número entre 1 y 5")
            @Max(value = 5, message = "Debe ser un número entre 1 y 5") Integer cantHabitaciones,
            @NotNull(message = "Debe ser un número entre 0 y 5")
            @Min(value = 0, message = "Debe ser un número entre 0 y 5")
            @Max(value = 5, message = "Debe ser un número entre 0 y 5") Integer cantCocheras,
            @NotBlank(message = "La descripción es obligatoria")
            @Size(max = 500, message = "Máximo 500 caracteres") String descripcion,
            @NotNull(message = "Debe seleccionar la moneda") Moneda moneda,
            @NotNull(message = "El precio debe ser mayor a 0")
            @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
            @DecimalMax(value = "999999999999.99", message = "El precio supera el máximo permitido")
            @Digits(integer = 12, fraction = 2, message = "El precio debe tener como máximo 2 decimales") BigDecimal precio,
            @NotNull(message = "Debe seleccionar la operación") Operacion operacion,
            @NotNull(message = "Estado inválido") EstadoPropiedad estado,
            boolean destacada,
            @Size(max = 300, message = "Máximo 300 caracteres") String motivo,
            List<Long> imagenesEliminar,
            Long imagenPrincipalId,
            Integer indicePrincipalNueva) {
    }

    public record ImagenDto(Long id, String ruta, boolean esPrincipal) {
        public static ImagenDto de(Imagen img) {
            return new ImagenDto(img.getId(), img.getRutaImagen(), img.isEsPrincipal());
        }
    }

    public record CreadorDto(Long id, String nombreCompleto) {
    }

    public record PropiedadCardDto(
            Long id, TipoPropiedad tipo, String direccion, int cantHabitaciones, int cantCocheras,
            Moneda moneda, BigDecimal precio, Operacion operacion, EstadoPropiedad estado,
            boolean destacada, String fotoPrincipal, LocalDate fechaPublicacion) {
        public static PropiedadCardDto de(Propiedad p) {
            return new PropiedadCardDto(p.getId(), p.getTipo(), p.getDireccion(), p.getCantHabitaciones(),
                    p.getCantCocheras(), p.getMoneda(), p.getPrecio(), p.getOperacion(), p.getEstado(),
                    p.isDestacada(), p.getFotoPrincipal(), p.getFechaPublicacion());
        }
    }

    public record PropiedadDetalleDto(
            Long id, TipoPropiedad tipo, String direccion, int cantHabitaciones, int cantCocheras,
            String descripcion, Moneda moneda, BigDecimal precio, Operacion operacion, EstadoPropiedad estado,
            boolean destacada, String fotoPrincipal, LocalDate fechaPublicacion,
            List<ImagenDto> imagenes, CreadorDto creador) {
        public static PropiedadDetalleDto de(Propiedad p) {
            List<ImagenDto> imgs = p.getImagenes().stream().map(ImagenDto::de).toList();
            CreadorDto creador = new CreadorDto(p.getEmpleado().getId(), p.getEmpleado().getNombreCompleto());
            return new PropiedadDetalleDto(p.getId(), p.getTipo(), p.getDireccion(), p.getCantHabitaciones(),
                    p.getCantCocheras(), p.getDescripcion(), p.getMoneda(), p.getPrecio(), p.getOperacion(),
                    p.getEstado(), p.isDestacada(), p.getFotoPrincipal(), p.getFechaPublicacion(), imgs, creador);
        }
    }

    public record PropiedadRespuesta(String mensaje, PropiedadDetalleDto propiedad) {
    }

    public record HistorialPropiedadDto(Long id, LocalDate fecha, LocalTime hora, String username,
            String nombreCompleto, String detalle) {
        public static HistorialPropiedadDto de(ModificacionPropiedad m) {
            return new HistorialPropiedadDto(m.getId(), m.getFecha(), m.getHora(),
                    m.getEmpleado().getUsername(), m.getEmpleado().getNombreCompleto(), m.getDetalle());
        }
    }
}
