package com.remin.common.seed;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;
import com.remin.propiedad.Imagen;
import com.remin.propiedad.Propiedad;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;
import com.remin.propiedad.PropiedadRepository;
import com.remin.storage.StorageService;

/** Carga inicial idempotente de usuarios semilla y 10 propiedades de Santa Fe Capital. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final EmpleadoRepository empleadoRepo;
    private final PropiedadRepository propiedadRepo;
    private final StorageService storage;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String gerentePassword;
    private final String empleadoPassword;

    public DataSeeder(
            EmpleadoRepository empleadoRepo,
            PropiedadRepository propiedadRepo,
            StorageService storage,
            PasswordEncoder passwordEncoder,
            Clock clock,
            @Value("${app.seed.gerente-password:Gerente123}") String gerentePassword,
            @Value("${app.seed.empleado-password:Empleado123}") String empleadoPassword) {
        this.empleadoRepo = empleadoRepo;
        this.propiedadRepo = propiedadRepo;
        this.storage = storage;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.gerentePassword = gerentePassword;
        this.empleadoPassword = empleadoPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedEmpleados();
        seedPropiedades();
    }

    @Transactional
    public void seedEmpleados() {
        if (empleadoRepo.count() > 0) {
            return;
        }
        LocalDate hoy = LocalDate.now(clock);

        Empleado gerente = new Empleado();
        gerente.setNombre("Martín");
        gerente.setApellido("Gómez");
        gerente.setTipoDocumento(TipoDocumento.DNI);
        gerente.setDocumento("30111222");
        gerente.setTelefono("+54 342 455-1000");
        gerente.setEmail("gerente@remin.com.ar");
        gerente.setUsername("gerente");
        gerente.setClave(passwordEncoder.encode(gerentePassword));
        gerente.setRol(Rol.GERENTE);
        gerente.setEstado(EstadoEmpleado.ACTIVO);
        gerente.setFechaIngreso(hoy);
        gerente.setDescripcionPersonal("Gerente general de Inmobiliaria RE\\MIN — Sucursal Santa Fe Capital.");
        empleadoRepo.save(gerente);

        Empleado empleado = new Empleado();
        empleado.setNombre("Lucía");
        empleado.setApellido("Fernández");
        empleado.setTipoDocumento(TipoDocumento.DNI);
        empleado.setDocumento("35222333");
        empleado.setTelefono("+54 342 455-2000");
        empleado.setEmail("empleado@remin.com.ar");
        empleado.setUsername("empleado");
        empleado.setClave(passwordEncoder.encode(empleadoPassword));
        empleado.setRol(Rol.EMPLEADO);
        empleado.setEstado(EstadoEmpleado.ACTIVO);
        empleado.setFechaIngreso(hoy);
        empleado.setDescripcionPersonal("Asesora inmobiliaria especializada en ventas y alquileres en Santa Fe Capital.");
        empleadoRepo.save(empleado);

        log.info("Datos semilla cargados: 2 empleados (gerente, empleado)");
    }

    @Transactional
    public void seedPropiedades() {
        if (propiedadRepo.count() > 0) {
            return;
        }
        Empleado gerente = empleadoRepo.findByUsername("gerente").orElse(null);
        Empleado empleado = empleadoRepo.findByUsername("empleado").orElse(gerente);
        if (gerente == null) {
            return;
        }

        LocalDate hoy = LocalDate.now(clock);
        record SeedProp(TipoPropiedad tipo, String direccion, String barrio, int hab, int coch, String desc,
                Moneda moneda, String precio, Operacion op, EstadoPropiedad estado, boolean destacada, int diasAtras,
                Empleado autor) {}

        List<SeedProp> lista = List.of(
                new SeedProp(TipoPropiedad.CASA, "Bv. Gálvez 1450", "Candioti Sur", 4, 2,
                        "Residencia de categoría sobre Boulevard Gálvez con patio parquizado, quincho con asador y piscina climatizada.",
                        Moneda.USD, "285000.00", Operacion.VENTA, EstadoPropiedad.ACTIVA, true, 1, gerente),
                new SeedProp(TipoPropiedad.DEPARTAMENTO, "San Martín 2380", "Centro", 2, 1,
                        "Departamento luminoso en piso alto con balcón al frente, cocina integrada y cochera cubierta.",
                        Moneda.USD, "118000.00", Operacion.VENTA, EstadoPropiedad.ACTIVA, true, 2, empleado),
                new SeedProp(TipoPropiedad.CASA, "Av. Almirante Brown 5820", "7 Jefes", 3, 2,
                        "Casa moderna frente a la Costanera con vista abierta a la laguna Setúbal y terraza solárium.",
                        Moneda.USD, "240000.00", Operacion.VENTA, EstadoPropiedad.ACTIVA, true, 3, gerente),
                new SeedProp(TipoPropiedad.DEPARTAMENTO, "25 de Mayo 1940", "Barrio Sur", 2, 1,
                        "Semipiso reciclado a nuevo a metros de Tribunales y Parque del Sur, bajas expensas.",
                        Moneda.ARS, "620000.00", Operacion.ALQUILER, EstadoPropiedad.ACTIVA, true, 4, empleado),
                new SeedProp(TipoPropiedad.CASA, "Javier de la Rosa 1120", "Guadalupe", 3, 2,
                        "Chalet tradicional en Barrio Guadalupe con amplio jardín, galería y dependencia de servicio.",
                        Moneda.USD, "195000.00", Operacion.VENTA, EstadoPropiedad.ACTIVA, true, 5, gerente),
                new SeedProp(TipoPropiedad.DEPARTAMENTO, "Marcial Candioti 3620", "Candioti Norte", 1, 0,
                        "Monoambiente dividido con balcón corrido, ideal inversión o estudiantes. Temporalmente archivada.",
                        Moneda.ARS, "390000.00", Operacion.ALQUILER, EstadoPropiedad.ARCHIVADA, true, 6, empleado),
                new SeedProp(TipoPropiedad.CASA, "Urquiza 1725", "Barrio Sur", 3, 1,
                        "Casa de época reciclada con patio interno, ambientes amplios y excelente ventilación cruzada.",
                        Moneda.USD, "162000.00", Operacion.VENTA, EstadoPropiedad.ACTIVA, false, 7, gerente),
                new SeedProp(TipoPropiedad.DEPARTAMENTO, "Rivadavia 3150", "Constituyentes", 3, 1,
                        "Departamento de 3 dormitorios con lavadero independiente y baulera, cercano a Av. Alem.",
                        Moneda.ARS, "780000.00", Operacion.ALQUILER, EstadoPropiedad.ACTIVA, false, 8, empleado),
                new SeedProp(TipoPropiedad.CASA, "Castelli 2840", "Mayoraz", 2, 1,
                        "Casa en planta baja con patio verde, cochera pasante y posibilidad de ampliación.",
                        Moneda.USD, "110000.00", Operacion.VENTA, EstadoPropiedad.ARCHIVADA, false, 9, empleado),
                new SeedProp(TipoPropiedad.DEPARTAMENTO, "Bv. Pellegrini 2710", "Mariano Comas", 2, 1,
                        "Departamento a estrenar con amenities, sum y parrilla. Operación concretada.",
                        Moneda.USD, "135000.00", Operacion.VENTA, EstadoPropiedad.VENDIDA, false, 10, gerente)
        );

        for (int i = 0; i < lista.size(); i++) {
            SeedProp sp = lista.get(i);
            Propiedad p = new Propiedad();
            p.setTipo(sp.tipo());
            p.setDireccion(sp.direccion());
            p.setCantHabitaciones(sp.hab());
            p.setCantCocheras(sp.coch());
            p.setDescripcion(sp.desc());
            p.setMoneda(sp.moneda());
            p.setPrecio(new BigDecimal(sp.precio()));
            p.setOperacion(sp.op());
            p.setEstado(sp.estado());
            p.setDestacada(sp.destacada());
            p.setFechaPublicacion(hoy.minusDays(sp.diasAtras()));
            p.setEmpleado(sp.autor());

            try {
                String etiqueta = (sp.tipo() == TipoPropiedad.CASA ? "Casa" : "Departamento") + " · " + sp.barrio();
                byte[] svg = SvgPlaceholderFactory.crear(sp.direccion(), etiqueta + " — Santa Fe Capital", i);
                String clave = storage.guardarBytes(svg, "propiedades", "svg", "image/svg+xml");
                p.agregarImagen(new Imagen(clave, true));
            } catch (RuntimeException ex) {
                log.warn("No se pudo subir imagen placeholder para {}: {}", sp.direccion(), ex.getMessage());
            }

            propiedadRepo.save(p);
        }

        log.info("Datos semilla cargados: {} propiedades en Santa Fe Capital", lista.size());
    }
}
