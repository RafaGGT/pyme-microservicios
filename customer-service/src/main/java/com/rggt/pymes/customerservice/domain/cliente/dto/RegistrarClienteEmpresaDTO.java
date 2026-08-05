package com.rggt.pymes.customerservice.domain.cliente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrarClienteEmpresaDTO(
        @NotBlank @Size(max = 150)
        String razonSocial,

        @NotBlank @Size(max = 20)
        String documentoIdentidad,

        @NotBlank @Email @Size(max = 150)
        String email,

        @NotBlank @Size(max = 20)
        String telefono,

        @Size(max = 255)
        String direccion,

        @Size(max = 500)
        String notas
) {
}