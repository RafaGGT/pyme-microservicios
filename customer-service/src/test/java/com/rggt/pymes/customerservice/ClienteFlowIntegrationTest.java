package com.rggt.pymes.customerservice;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClienteFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${api.security.token.secret}")
    private String secret;

    private String tokenPara(String rol) {
        var algoritmo = Algorithm.HMAC256(secret);
        return JWT.create()
                .withIssuer("Api Bodega")
                .withSubject("test_" + UUID.randomUUID().toString().substring(0, 8))
                .withClaim("type", "access")
                .withClaim("role", rol)
                .withExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                .sign(algoritmo);
    }

    @Test
    void registrarClientePersona_yObtenerlo() throws Exception {
        var token = tokenPara("VENDEDOR");
        var doc = "P" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "nombre", "Rafael",
                "apellido", "Gonzalez",
                "documentoIdentidad", doc,
                "email", doc + "@test.cl",
                "telefono", "+56911111111",
                "direccion", "Chillan",
                "notas", "Cliente frecuente"
        ));

        var response = mockMvc.perform(post("/api/clientes/persona")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("PERSONA"))
                .andExpect(jsonPath("$.nombreParaMostrar").value("Rafael Gonzalez"))
                .andReturn();

        var id = objectMapper.readTree(response.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/clientes/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("PERSONA"));
    }

    @Test
    void registrarClienteEmpresa_yObtenerlo() throws Exception {
        var token = tokenPara("VENDEDOR");
        var doc = "E" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "razonSocial", "Ferreteria Los Andes SpA",
                "documentoIdentidad", doc,
                "email", doc + "@empresa.cl",
                "telefono", "+56922222222",
                "direccion", "Santiago"
        ));

        mockMvc.perform(post("/api/clientes/empresa")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("EMPRESA"))
                .andExpect(jsonPath("$.nombreParaMostrar").value("Ferreteria Los Andes SpA"));
    }

    @Test
    void registrarClientePersona_conDocumentoDuplicado_deberiaDevolver409() throws Exception {
        var token = tokenPara("VENDEDOR");
        var doc = "DUP" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "nombre", "Cliente",
                "apellido", "Uno",
                "documentoIdentidad", doc,
                "email", doc + "-1@test.cl",
                "telefono", "+56933333333"
        ));

        mockMvc.perform(post("/api/clientes/persona")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated());

        var bodyDuplicado = objectMapper.writeValueAsString(Map.of(
                "nombre", "Cliente",
                "apellido", "Dos",
                "documentoIdentidad", doc,
                "email", doc + "-2@test.cl",
                "telefono", "+56944444444"
        ));

        mockMvc.perform(post("/api/clientes/persona")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(bodyDuplicado))
                .andExpect(status().isConflict());
    }

    @Test
    void registrarCliente_conRolEmpleado_deberiaDevolver403() throws Exception {
        var token = tokenPara("EMPLEADO");

        var body = objectMapper.writeValueAsString(Map.of(
                "nombre", "No",
                "apellido", "Deberia",
                "documentoIdentidad", "X" + UUID.randomUUID().toString().substring(0, 8),
                "email", "no@test.cl",
                "telefono", "+56900000000"
        ));

        mockMvc.perform(post("/api/clientes/persona")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void desactivarCliente_conRolAdmin_deberiaFuncionar() throws Exception {
        var tokenVendedor = tokenPara("VENDEDOR");
        var tokenAdmin = tokenPara("ADMIN");
        var doc = "DEL" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "nombre", "Cliente",
                "apellido", "AEliminar",
                "documentoIdentidad", doc,
                "email", doc + "@test.cl",
                "telefono", "+56955555555"
        ));

        var response = mockMvc.perform(post("/api/clientes/persona")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        var id = objectMapper.readTree(response.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/clientes/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        // Ya no debería aparecer en el listado de activos
        mockMvc.perform(get("/api/clientes")
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());
    }

    @Test
    void desactivarCliente_conRolVendedor_deberiaDevolver403() throws Exception {
        var tokenVendedor = tokenPara("VENDEDOR");
        var doc = "DEL2" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "nombre", "Cliente",
                "apellido", "Protegido",
                "documentoIdentidad", doc,
                "email", doc + "@test.cl",
                "telefono", "+56966666666"
        ));

        var response = mockMvc.perform(post("/api/clientes/persona")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        var id = objectMapper.readTree(response.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/clientes/" + id)
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());
    }
}