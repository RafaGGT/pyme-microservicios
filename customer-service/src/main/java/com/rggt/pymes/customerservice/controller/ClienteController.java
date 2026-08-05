package com.rggt.pymes.customerservice.controller;

import com.rggt.pymes.customerservice.domain.cliente.Cliente;
import com.rggt.pymes.customerservice.domain.cliente.ClienteEmpresa;
import com.rggt.pymes.customerservice.domain.cliente.ClientePersona;
import com.rggt.pymes.customerservice.domain.cliente.dto.DetallesClienteDTO;
import com.rggt.pymes.customerservice.domain.cliente.dto.RegistrarClienteEmpresaDTO;
import com.rggt.pymes.customerservice.domain.cliente.dto.RegistrarClientePersonaDTO;
import com.rggt.pymes.customerservice.domain.cliente.repository.ClienteRepository;
import com.rggt.pymes.customerservice.domain.cliente.validation.ValidarCrearClienteEmpresa;
import com.rggt.pymes.customerservice.domain.cliente.validation.ValidarCrearClientePersona;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private List<ValidarCrearClientePersona> crearPersonaValidador;
    @Autowired
    private List<ValidarCrearClienteEmpresa> crearEmpresaValidador;

    @GetMapping
    public ResponseEntity<List<DetallesClienteDTO>> listar() {
        var clientes = clienteRepository.findByActivoTrue()
                .stream()
                .map(DetallesClienteDTO::new)
                .toList();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetallesClienteDTO> obtener(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .map(c -> ResponseEntity.ok(new DetallesClienteDTO(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/persona")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<DetallesClienteDTO> registrarPersona(
            @RequestBody @Valid RegistrarClientePersonaDTO datos,
            UriComponentsBuilder uriComponentsBuilder) {

        crearPersonaValidador.forEach(v -> v.validate(datos));

        var cliente = new ClientePersona(datos);
        clienteRepository.save(cliente);

        var uri = uriComponentsBuilder.path("/api/clientes/{id}")
                .buildAndExpand(cliente.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesClienteDTO(cliente));
    }

    @PostMapping("/empresa")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<DetallesClienteDTO> registrarEmpresa(
            @RequestBody @Valid RegistrarClienteEmpresaDTO datos,
            UriComponentsBuilder uriComponentsBuilder) {

        crearEmpresaValidador.forEach(v -> v.validate(datos));

        var cliente = new ClienteEmpresa(datos);
        clienteRepository.save(cliente);

        var uri = uriComponentsBuilder.path("/api/clientes/{id}")
                .buildAndExpand(cliente.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesClienteDTO(cliente));
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        var cliente = clienteRepository.findById(id).orElse(null);
        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }
        cliente.setActivo(false);
        return ResponseEntity.noContent().build();
    }
}