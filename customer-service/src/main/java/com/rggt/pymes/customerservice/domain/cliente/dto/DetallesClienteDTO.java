package com.rggt.pymes.customerservice.domain.cliente.dto;

import com.rggt.pymes.customerservice.domain.cliente.Cliente;

public record DetallesClienteDTO(
        Long id,
        String tipo,
        String nombreParaMostrar,
        String documentoIdentidad,
        String email,
        String telefono,
        String direccion,
        String notas,
        boolean activo
) {
    public DetallesClienteDTO(Cliente cliente) {
        this(
                cliente.getId(),
                cliente.tipo(),
                cliente.nombreParaMostrar(),
                cliente.getDocumentoIdentidad(),
                cliente.getEmail(),
                cliente.getTelefono(),
                cliente.getDireccion(),
                cliente.getNotas(),
                cliente.isActivo()
        );
    }
}