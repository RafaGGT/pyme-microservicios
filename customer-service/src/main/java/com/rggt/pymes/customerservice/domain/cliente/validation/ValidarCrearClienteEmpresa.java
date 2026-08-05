package com.rggt.pymes.customerservice.domain.cliente.validation;

import com.rggt.pymes.customerservice.domain.cliente.dto.RegistrarClienteEmpresaDTO;

public interface ValidarCrearClienteEmpresa {
    void validate(RegistrarClienteEmpresaDTO datos);
}