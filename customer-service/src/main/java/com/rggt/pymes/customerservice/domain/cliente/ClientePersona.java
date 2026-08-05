package com.rggt.pymes.customerservice.domain.cliente;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.rggt.pymes.customerservice.domain.cliente.dto.RegistrarClientePersonaDTO;

@Entity
@DiscriminatorValue("PERSONA")
@Getter @Setter @NoArgsConstructor
public class ClientePersona extends Cliente {
    @Column(nullable = false)
    private String nombre;
    @Column(nullable = false)
    private String apellido;

    @Override
    public String nombreParaMostrar() {
        return nombre + " " + apellido;
    }

    @Override
    public String tipo() {
        return "PERSONA";
    }

    public ClientePersona(RegistrarClientePersonaDTO datos) {
        this.nombre = datos.nombre();
        this.apellido = datos.apellido();
        this.setDocumentoIdentidad(datos.documentoIdentidad());
        this.setEmail(datos.email());
        this.setTelefono(datos.telefono());
        this.setDireccion(datos.direccion());
        this.setNotas(datos.notas());
    }
}