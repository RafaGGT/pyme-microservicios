package com.rggt.pymes.customerservice.domain.cliente;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.rggt.pymes.customerservice.domain.cliente.dto.RegistrarClienteEmpresaDTO;

@Entity
@DiscriminatorValue("EMPRESA")
@Getter @Setter @NoArgsConstructor
public class ClienteEmpresa extends Cliente {
    @Column(nullable = false)
    private String razonSocial;

    @Override
    public String nombreParaMostrar() {
        return razonSocial;
    }

    @Override
    public String tipo() {
        return "EMPRESA";
    }

    public ClienteEmpresa(RegistrarClienteEmpresaDTO datos) {
        this.razonSocial = datos.razonSocial();
        this.setDocumentoIdentidad(datos.documentoIdentidad());
        this.setEmail(datos.email());
        this.setTelefono(datos.telefono());
        this.setDireccion(datos.direccion());
        this.setNotas(datos.notas());
    }
}