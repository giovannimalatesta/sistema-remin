package com.remin.empleado;

import java.time.LocalDate;
import java.time.LocalTime;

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
@Table(name = "modificacion_empleado")
public class ModificacionEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_gerente", nullable = false)
    private Empleado gerente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_trabajador_modificado", nullable = false)
    private Empleado trabajador;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(name = "descripcion_cambio", length = 1000, nullable = false)
    private String descripcionCambio;

    protected ModificacionEmpleado() {
    }

    public ModificacionEmpleado(Empleado gerente, Empleado trabajador, LocalDate fecha, LocalTime hora, String descripcion) {
        this.gerente = gerente;
        this.trabajador = trabajador;
        this.fecha = fecha;
        this.hora = hora;
        this.descripcionCambio = descripcion;
    }

    public Long getId() { return id; }
    public Empleado getGerente() { return gerente; }
    public Empleado getTrabajador() { return trabajador; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHora() { return hora; }
    public String getDescripcionCambio() { return descripcionCambio; }
}
