package com.rggt.pymes.salesservice.domain.venta.dto;

import com.rggt.pymes.salesservice.domain.detalle.dto.ItemVentaDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record RegistrarVentaDTO(
        @NotEmpty(message = "La venta debe tener al menos un producto")
        @Valid
        List<ItemVentaDTO> items
) {
}