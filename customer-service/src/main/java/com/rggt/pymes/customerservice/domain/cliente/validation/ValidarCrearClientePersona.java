package com.rggt.pymes.customerservice.domain.cliente.validation;

import com.rggt.pymes.customerservice.domain.cliente.dto.RegistrarClientePersonaDTO;

public interface ValidarCrearClientePersona {
    void validate(RegistrarClientePersonaDTO datos);
}