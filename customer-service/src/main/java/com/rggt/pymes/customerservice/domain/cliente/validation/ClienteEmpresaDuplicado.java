package com.rggt.pymes.customerservice.domain.cliente.validation;

import com.rggt.pymes.customerservice.domain.cliente.repository.ClienteRepository;
import com.rggt.pymes.customerservice.domain.cliente.dto.RegistrarClienteEmpresaDTO;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ClienteEmpresaDuplicado implements ValidarCrearClienteEmpresa {

    @Autowired
    private ClienteRepository clienteRepository;

    @Override
    public void validate(RegistrarClienteEmpresaDTO datos) {
        if (clienteRepository.existsByDocumentoIdentidad(datos.documentoIdentidad())) {
            throw new ValidationException("Ya existe un cliente con ese documento de identidad");
        }
        if (clienteRepository.existsByEmail(datos.email())) {
            throw new ValidationException("Ya existe un cliente con ese email");
        }
    }
}