package com.rggt.pymes.authservice.domain.user.validation.update;

import com.rggt.pymes.authservice.domain.user.dto.ModificarUsuarioDTO;

public interface ValidarActualizarUsuario {
    void validate(ModificarUsuarioDTO data);
}