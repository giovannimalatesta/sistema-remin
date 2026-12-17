package com.remin.propiedad;

import java.time.LocalDate;
import java.time.LocalTime;

import com.remin.empleado.Empleado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "modificacion_propiedad")
public class ModificacionPropiedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_modificacion")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_propiedad", nullable = false)
    private Propiedad propiedad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(length = 1000, nullable = false)
    private String detalle;

    protected ModificacionPropiedad() {
    }

    public ModificacionPropiedad(Propiedad propiedad, Empleado empleado, LocalDate fecha, LocalTime hora, String detalle) {
        this.propiedad = propiedad;
        this.empleado = empleado;
        this.fecha = fecha;
        this.hora = hora;
        this.detalle = detalle;
    }

    public Long getId() { return id; }
    public Propiedad getPropiedad() { return propiedad; }
    public Empleado getEmpleado() { return empleado; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHora() { return hora; }
    public String getDetalle() { return detalle; }
}
