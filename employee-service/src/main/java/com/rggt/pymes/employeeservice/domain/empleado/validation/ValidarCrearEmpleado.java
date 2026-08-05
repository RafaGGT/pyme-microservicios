package com.rggt.pymes.employeeservice.domain.empleado.validation;

import com.rggt.pymes.employeeservice.domain.empleado.dto.RegistrarEmpleadoDTO;

public interface ValidarCrearEmpleado {
    void validate(RegistrarEmpleadoDTO datos);
}