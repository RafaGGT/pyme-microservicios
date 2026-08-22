package com.rggt.pymes.authservice.domain.user.dto;

import com.rggt.pymes.authservice.domain.user.Role;

public record ModificarCuentaDTO(Role role, Boolean habilitado) {}