package com.rggt.pymes.employeeservice.domain.asistencia.dto;

import com.rggt.pymes.employeeservice.domain.asistencia.RegistroAsistencia;

import java.time.LocalDate;
import java.time.LocalTime;

public record DetallesAsistenciaDTO(
        Long id,
        Long empleadoId,
        LocalDate fecha,
        LocalTime horaEntrada,
        LocalTime horaSalida
) {
    public DetallesAsistenciaDTO(RegistroAsistencia registro) {
        this(
                registro.getId(),
                registro.getEmpleado().getId(),
                registro.getFecha(),
                registro.getHoraEntrada(),
                registro.getHoraSalida()
        );
    }
}