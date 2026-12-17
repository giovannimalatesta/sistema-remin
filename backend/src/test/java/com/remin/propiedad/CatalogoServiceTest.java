package com.remin.propiedad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import com.remin.common.error.ApiException;
import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;
import com.remin.empleado.ModificacionEmpleadoRepository;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.OrdenCatalogo;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;

@SpringBootTest
@ActiveProfiles("test")
class CatalogoServiceTest {

    @Autowired CatalogoService catalogoService;
    @Autowired PropiedadRepository propiedadRepo;
    @Autowired ModificacionPropiedadRepository modRepo;
    @Autowired ModificacionEmpleadoRepository modEmpRepo;
    @Autowired EmpleadoRepository empleadoRepo;
    @Autowired PasswordEncoder passwordEncoder;

    private Empleado autor;

    @BeforeEach
    void setUp() {
        modRepo.deleteAll();
        propiedadRepo.deleteAll();
        modEmpRepo.deleteAll();
        empleadoRepo.deleteAll();

        Empleado e = new Empleado();
        e.setNombre("Martín");
        e.setApellido("Gómez");
        e.setTipoDocumento(TipoDocumento.DNI);
        e.setDocumento("30111222");
        e.setEmail("gerente@remin.com.ar");
        e.setUsername("gerente");
        e.setClave(passwordEncoder.encode("Gerente123"));
        e.setRol(Rol.GERENTE);
        e.setEstado(EstadoEmpleado.ACTIVO);
        e.setFechaIngreso(LocalDate.of(2026, 1, 1));
        autor = empleadoRepo.save(e);

        // 6 destacadas + 4 normales + 1 vendida
        LocalDate base = LocalDate.of(2026, 6, 1);
        for (int i = 1; i <= 6; i++) {
            guardar("Destacada " + i, true, EstadoPropiedad.ACTIVA, new BigDecimal(100000 + i * 1000), base.plusDays(i));
        }
        for (int i = 1; i <= 4; i++) {
            guardar("Normal " + i, false, EstadoPropiedad.ACTIVA, new BigDecimal(50000 + i * 1000), base.plusDays(10 + i));
        }
        guardar("Vendida 1", true, EstadoPropiedad.VENDIDA, new BigDecimal(300000), base.plusDays(30));
    }

    private void guardar(String dir, boolean destacada, EstadoPropiedad estado, BigDecimal precio, LocalDate fecha) {
        Propiedad p = new Propiedad();
        p.setTipo(TipoPropiedad.CASA);
        p.setDireccion(dir);
        p.setCantHabitaciones(3);
        p.setCantCocheras(1);
        p.setDescripcion("Descripción de prueba");
        p.setMoneda(Moneda.USD);
        p.setPrecio(precio);
        p.setOperacion(Operacion.VENTA);
        p.setEstado(estado);
        p.setDestacada(destacada);
        p.setFechaPublicacion(fecha);
        p.setEmpleado(autor);
        propiedadRepo.save(p);
    }

    @Test
    void top4DestacadasPrimeroSinDuplicadosEntrePaginasYVendidaOculta() {
        var p0 = catalogoService.buscar(null, null, null, null, null, null, null, OrdenCatalogo.RECIENTES, 0, 5);
        var p1 = catalogoService.buscar(null, null, null, null, null, null, null, OrdenCatalogo.RECIENTES, 1, 5);

        assertThat(p0.totalElementos()).isEqualTo(10);
        assertThat(p0.contenido()).hasSize(5);
        assertThat(p1.contenido()).hasSize(5);

        // Primeras 4 son las 4 destacadas más recientes (Destacada 6, 5, 4, 3)
        assertThat(p0.contenido().subList(0, 4).stream().map(c -> c.direccion()).toList())
                .containsExactly("Destacada 6", "Destacada 5", "Destacada 4", "Destacada 3");
        // 5ta es la más reciente del resto (Normal 4, ya que tiene fecha base+14)
        assertThat(p0.contenido().get(4).direccion()).isEqualTo("Normal 4");

        Set<Long> ids = new HashSet<>();
        p0.contenido().forEach(c -> ids.add(c.id()));
        p1.contenido().forEach(c -> ids.add(c.id()));
        assertThat(ids).hasSize(10);

        // Con filtro VENDIDA aparece la vendida
        var vendidas = catalogoService.buscar(null, null, EstadoPropiedad.VENDIDA, null, null, null, null,
                OrdenCatalogo.RECIENTES, 0, 16);
        assertThat(vendidas.totalElementos()).isEqualTo(1);
        assertThat(vendidas.contenido().get(0).direccion()).isEqualTo("Vendida 1");
    }

    @Test
    void ordenPorPrecioNoPriorizaDestacadasYValidaRango() {
        var asc = catalogoService.buscar(null, null, null, null, null, null, null, OrdenCatalogo.PRECIO_ASC, 0, 16);
        List<BigDecimal> precios = asc.contenido().stream().map(c -> c.precio()).toList();
        assertThat(precios).isSorted();

        assertThatThrownBy(() -> catalogoService.buscar(null, null, null, null, null,
                new BigDecimal("200"), new BigDecimal("100"), OrdenCatalogo.RECIENTES, 0, 16))
                .isInstanceOf(ApiException.class)
                .hasMessage("El precio mínimo debe ser menor al máximo");
    }
}
