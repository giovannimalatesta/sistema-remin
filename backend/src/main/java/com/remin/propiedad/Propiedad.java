package com.remin.propiedad;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.remin.empleado.Empleado;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "propiedad", indexes = {
        @Index(name = "idx_propiedad_estado_fecha", columnList = "estado, fecha_publicacion"),
        @Index(name = "idx_propiedad_destacada", columnList = "destacada")
})
public class Propiedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private TipoPropiedad tipo;

    @Column(length = 50, nullable = false)
    private String direccion;

    @Column(name = "cant_habitaciones", nullable = false)
    private int cantHabitaciones;

    @Column(name = "cant_cocheras", nullable = false)
    private int cantCocheras;

    @Column(length = 500, nullable = false)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private Moneda moneda;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal precio;

    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    private Operacion operacion;

    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    private EstadoPropiedad estado;

    @Column(nullable = false)
    private boolean destacada = false;

    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDate fechaPublicacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @OneToMany(mappedBy = "propiedad", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Imagen> imagenes = new ArrayList<>();

    public void agregarImagen(Imagen imagen) {
        imagen.setPropiedad(this);
        imagenes.add(imagen);
    }

    public String getFotoPrincipal() {
        return imagenes.stream()
                .filter(Imagen::isEsPrincipal)
                .map(Imagen::getRutaImagen)
                .findFirst()
                .orElseGet(() -> imagenes.isEmpty() ? null : imagenes.get(0).getRutaImagen());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TipoPropiedad getTipo() { return tipo; }
    public void setTipo(TipoPropiedad tipo) { this.tipo = tipo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public int getCantHabitaciones() { return cantHabitaciones; }
    public void setCantHabitaciones(int cantHabitaciones) { this.cantHabitaciones = cantHabitaciones; }
    public int getCantCocheras() { return cantCocheras; }
    public void setCantCocheras(int cantCocheras) { this.cantCocheras = cantCocheras; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Moneda getMoneda() { return moneda; }
    public void setMoneda(Moneda moneda) { this.moneda = moneda; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Operacion getOperacion() { return operacion; }
    public void setOperacion(Operacion operacion) { this.operacion = operacion; }
    public EstadoPropiedad getEstado() { return estado; }
    public void setEstado(EstadoPropiedad estado) { this.estado = estado; }
    public boolean isDestacada() { return destacada; }
    public void setDestacada(boolean destacada) { this.destacada = destacada; }
    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public List<Imagen> getImagenes() { return imagenes; }
}
