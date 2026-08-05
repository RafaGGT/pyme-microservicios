package com.rggt.pymes.employeeservice.domain.empleado;

import com.rggt.pymes.employeeservice.domain.empleado.dto.ModificarEmpleadoDTO;
import com.rggt.pymes.employeeservice.domain.empleado.dto.RegistrarEmpleadoDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "empleados")
@Getter
@Setter
@NoArgsConstructor
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Vincula con el Usuario de auth-service -- NO es una foreign key real
    // (bases de datos distintas), es el mismo criterio que "usuario" en
    // MovimientoStock de inventory-service.
    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false)
    private String cargo;

    @Column(nullable = false)
    private String departamento;

    @Column(nullable = false)
    private LocalDate fechaContratacion;

    // Dato sensible -- el controller debe restringir quién puede leerlo
    @Column(nullable = false)
    private BigDecimal sueldo;

    @Column(nullable = false)
    private boolean activo = true;

    public Empleado(RegistrarEmpleadoDTO datos) {
        this.username = datos.username();
        this.nombre = datos.nombre();
        this.apellido = datos.apellido();
        this.cargo = datos.cargo();
        this.departamento = datos.departamento();
        this.fechaContratacion = datos.fechaContratacion();
        this.sueldo = datos.sueldo();
        this.activo = true;
    }

    // Actualización parcial -- mismo patrón que Producto.actualizarDatos()
    public void actualizarDatos(ModificarEmpleadoDTO datos) {
        if (datos.cargo() != null) {
            this.cargo = datos.cargo();
        }
        if (datos.departamento() != null) {
            this.departamento = datos.departamento();
        }
        if (datos.sueldo() != null) {
            this.sueldo = datos.sueldo();
        }
    }
}