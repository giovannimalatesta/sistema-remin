package com.remin.common.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.ModificacionEmpleadoRepository;
import com.remin.propiedad.CatalogoService;
import com.remin.propiedad.ModificacionPropiedadRepository;
import com.remin.propiedad.PropiedadEnums.OrdenCatalogo;
import com.remin.propiedad.PropiedadRepository;
import com.remin.storage.StorageService;

@SpringBootTest
@ActiveProfiles("test")
class DataSeederTest {

    @Autowired EmpleadoRepository empleadoRepo;
    @Autowired ModificacionEmpleadoRepository modEmpRepo;
    @Autowired PropiedadRepository propiedadRepo;
    @Autowired ModificacionPropiedadRepository modPropRepo;
    @Autowired StorageService storage;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired Clock clock;
    @Autowired CatalogoService catalogoService;

    @BeforeEach
    void limpiar() {
        modPropRepo.deleteAll();
        propiedadRepo.deleteAll();
        modEmpRepo.deleteAll();
        empleadoRepo.deleteAll();
    }

    @Test
    void seederEsIdempotenteYCatalogoDefaultOcultaVendida() {
        DataSeeder seeder = new DataSeeder(empleadoRepo, propiedadRepo, storage, passwordEncoder, clock,
                "Gerente123", "Empleado123");
        seeder.seedEmpleados();
        seeder.seedEmpleados();
        seeder.seedPropiedades();
        seeder.seedPropiedades();

        assertThat(empleadoRepo.count()).isEqualTo(2);
        assertThat(propiedadRepo.count()).isEqualTo(10);

        var pagina = catalogoService.buscar(null, null, null, null, null, null, null, OrdenCatalogo.RECIENTES, 0, 16);
        assertThat(pagina.totalElementos()).isEqualTo(9);
        assertThat(pagina.contenido().subList(0, 4)).allMatch(p -> p.destacada());
    }
}
