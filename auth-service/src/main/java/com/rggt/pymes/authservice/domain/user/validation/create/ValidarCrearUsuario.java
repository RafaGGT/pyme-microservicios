package com.rggt.pymes.authservice.domain.user.validation.create;

import com.rggt.pymes.authservice.domain.user.dto.RegisterDTO;

public interface ValidarCrearUsuario {
    void validate(RegisterDTO data);
}