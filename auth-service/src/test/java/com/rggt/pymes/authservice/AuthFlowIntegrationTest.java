package com.rggt.pymes.authservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rggt.pymes.authservice.domain.user.Usuario;
import com.rggt.pymes.authservice.domain.user.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // cada test corre en su propia transacción y se revierte al final: no ensucia la BD
class AuthFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Genera un username único por corrida para no chocar con datos que ya tengas en la BD
    private String usernameDePrueba() {
        return "test_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String bodyRegistro(String username) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "nombre", "Test",
                "apellido", "User",
                "email", username + "@test.cl",
                "telefono", "+569" + username.hashCode(),
                "direccion", "Direccion de prueba",
                "username", username,
                "password", "clave12345"
        ));
    }

    @Test
    void flujoCompleto_registro_login_endpointProtegido() throws Exception {
        var username = usernameDePrueba();

        // 1. Registro debe devolver 201 y el usuario creado (sin password)
        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType("application/json")
                        .content(bodyRegistro(username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.password").doesNotExist());

        // 2. Login con esas mismas credenciales debe devolver un token
        var loginBody = objectMapper.writeValueAsString(Map.of(
                "username", username,
                "password", "clave12345"
        ));

        var loginResponse = mockMvc.perform(post("/api/auth")
                        .contentType("application/json")
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        var token = objectMapper.readTree(loginResponse.getResponse().getContentAsString())
                .get("token").asText();

        // 3. El endpoint protegido, CON token, debe devolver el usuario
        mockMvc.perform(get("/api/usuarios/" + username)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    void endpointProtegido_sinToken_deberiaDevolver401() throws Exception {
        mockMvc.perform(get("/api/usuarios/cualquiera"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endpointProtegido_conTokenInvalido_deberiaDevolver401() throws Exception {
        mockMvc.perform(get("/api/usuarios/cualquiera")
                        .header("Authorization", "Bearer un.token.invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registro_conUsernameDuplicado_deberiaDevolver409() throws Exception {
        var username = usernameDePrueba();

        // Primer registro: debe pasar
        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType("application/json")
                        .content(bodyRegistro(username)))
                .andExpect(status().isCreated());

        // Segundo registro con el MISMO username: debe rechazarse
        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType("application/json")
                        .content(bodyRegistro(username)))
                .andExpect(status().isConflict());
    }

    @Test
    void endpointProtegido_conUsuarioDeshabilitado_deberiaDevolver401() throws Exception {
        var username = usernameDePrueba();

        // 1. Registro normal
        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType("application/json")
                        .content(bodyRegistro(username)))
                .andExpect(status().isCreated());

        // 2. Login: obtenemos un token válido MIENTRAS el usuario todavía está habilitado
        var loginBody = objectMapper.writeValueAsString(Map.of(
                "username", username,
                "password", "clave12345"
        ));

        var loginResponse = mockMvc.perform(post("/api/auth")
                        .contentType("application/json")
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();

        var token = objectMapper.readTree(loginResponse.getResponse().getContentAsString())
                .get("token").asText();

        // 3. Deshabilitamos al usuario directo en la BD (todavía no existe un
        // endpoint HTTP para esto, así que simulamos lo que haría un admin)
        var usuario = (Usuario) usuarioRepository.findByUsername(username);
        usuario.setHabilitado(false);
        usuarioRepository.save(usuario);

        // 4. El MISMO token, que sigue siendo válido y sin expirar, ahora debe
        // ser rechazado porque el usuario detrás de él está deshabilitado
        mockMvc.perform(get("/api/usuarios/" + username)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }
}