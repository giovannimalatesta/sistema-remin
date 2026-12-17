package com.remin.empleado;

import java.time.LocalDate;

import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "empleado")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50, nullable = false)
    private String nombre;

    @Column(length = 50, nullable = false)
    private String apellido;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", length = 15, nullable = false)
    private TipoDocumento tipoDocumento;

    @Column(length = 30, nullable = false, unique = true)
    private String documento;

    @Column(length = 30)
    private String telefono;

    @Column(length = 120, nullable = false, unique = true)
    private String email;

    @Column(length = 15, nullable = false, unique = true)
    private String username;

    @Column(length = 255, nullable = false)
    private String clave;

    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    private EstadoEmpleado estado;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "descripcion_personal", length = 500)
    private String descripcionPersonal;

    @Column(name = "foto_perfil", length = 255)
    private String fotoPerfil;

    public boolean isActivo() {
        return estado == EstadoEmpleado.ACTIVO;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public EstadoEmpleado getEstado() { return estado; }
    public void setEstado(EstadoEmpleado estado) { this.estado = estado; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public String getDescripcionPersonal() { return descripcionPersonal; }
    public void setDescripcionPersonal(String descripcionPersonal) { this.descripcionPersonal = descripcionPersonal; }
    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }
}
