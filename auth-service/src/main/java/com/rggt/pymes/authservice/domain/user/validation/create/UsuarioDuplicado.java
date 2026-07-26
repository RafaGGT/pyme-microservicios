package com.rggt.pymes.authservice.domain.user.validation.create;


import com.rggt.pymes.authservice.domain.user.dto.RegisterDTO;
import com.rggt.pymes.authservice.domain.user.repository.UsuarioRepository;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UsuarioDuplicado implements ValidarCrearUsuario{
    @Autowired
    private UsuarioRepository repository;

    @Override
    public void validate(RegisterDTO data) {
        var usuarioDuplicado = repository.findByUsername(data.username());
        if(usuarioDuplicado != null){
            throw new ValidationException("Este usuario ya existe.");
        }

        var emailDuplicado = repository.findByEmail(data.email());
        if(emailDuplicado != null){
            throw new ValidationException("Este email ya existe.");
        }

        if(repository.existsByTelefono(data.telefono())){
            throw new ValidationException("Este teléfono ya está en uso.");
        }
    }
}