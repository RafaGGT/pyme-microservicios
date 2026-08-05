package com.rggt.pymes.employeeservice.domain.empleado.validation;

import com.rggt.pymes.employeeservice.domain.empleado.dto.RegistrarEmpleadoDTO;
import com.rggt.pymes.employeeservice.domain.empleado.repository.EmpleadoRepository;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EmpleadoDuplicado implements ValidarCrearEmpleado {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Override
    public void validate(RegistrarEmpleadoDTO datos) {
        if (empleadoRepository.existsByUsername(datos.username())) {
            throw new ValidationException("Ya existe un registro de empleado para ese username");
        }
    }
}