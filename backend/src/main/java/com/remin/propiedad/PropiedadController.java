package com.remin.propiedad;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.security.UsuarioAutenticado;
import com.remin.common.web.DtoValidator;
import com.remin.common.web.PaginaDto;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.OrdenCatalogo;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;
import com.remin.propiedad.dto.PropiedadDtos.HistorialPropiedadDto;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadCardDto;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadCreateDto;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadDetalleDto;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadRespuesta;
import com.remin.propiedad.dto.PropiedadDtos.PropiedadUpdateDto;

@RestController
@RequestMapping("/api/propiedades")
public class PropiedadController {

    private final CatalogoService catalogoService;
    private final PropiedadService propiedadService;
    private final DtoValidator dtoValidator;

    public PropiedadController(CatalogoService catalogoService, PropiedadService propiedadService,
            DtoValidator dtoValidator) {
        this.catalogoService = catalogoService;
        this.propiedadService = propiedadService;
        this.dtoValidator = dtoValidator;
    }

    @GetMapping
    public PaginaDto<PropiedadCardDto> listar(
            @RequestParam(required = false) Operacion operacion,
            @RequestParam(required = false) TipoPropiedad tipo,
            @RequestParam(required = false) EstadoPropiedad estado,
            @RequestParam(required = false) Moneda moneda,
            @RequestParam(required = false) Integer cantHabitaciones,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(defaultValue = "RECIENTES") OrdenCatalogo orden,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "16") int size,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        return catalogoService.buscar(operacion, tipo, estado, moneda, cantHabitaciones,
                precioMin, precioMax, orden, page, size, auth != null);
    }

    @GetMapping("/{id}")
    public PropiedadDetalleDto obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        return propiedadService.obtener(id, auth != null);
    }

    @GetMapping("/{id}/historial")
    public List<HistorialPropiedadDto> historial(@PathVariable Long id) {
        return propiedadService.historial(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PropiedadRespuesta> crear(
            @RequestPart("datos") String datosJson,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos,
            @RequestParam(value = "indicePrincipal", required = false) Integer indicePrincipal,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        PropiedadCreateDto dto = dtoValidator.leerYValidar(datosJson, PropiedadCreateDto.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propiedadService.crear(dto, fotos, indicePrincipal, auth.id()));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PropiedadRespuesta actualizar(
            @PathVariable Long id,
            @RequestPart("datos") String datosJson,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos,
            @AuthenticationPrincipal UsuarioAutenticado auth) {
        PropiedadUpdateDto dto = dtoValidator.leerYValidar(datosJson, PropiedadUpdateDto.class);
        return propiedadService.actualizar(id, dto, fotos, auth.id());
    }
}
