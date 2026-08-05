package com.rggt.pymes.employeeservice;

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
class EmpleadoFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${api.security.token.secret}")
    private String secret;

    private String tokenPara(String username, String rol) {
        var algoritmo = Algorithm.HMAC256(secret);
        return JWT.create()
                .withIssuer("Api Bodega")
                .withSubject(username)
                .withClaim("type", "access")
                .withClaim("role", rol)
                .withExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                .sign(algoritmo);
    }

    @Test
    void registrarEmpleado_yConsultarloConSueldoComoAdmin() throws Exception {
        var tokenAdmin = tokenPara("admin_" + UUID.randomUUID().toString().substring(0, 8), "ADMIN");
        var username = "emp_" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "username", username,
                "nombre", "Juan",
                "apellido", "Perez",
                "cargo", "Vendedor",
                "departamento", "Ventas",
                "fechaContratacion", "2026-01-15",
                "sueldo", 650000
        ));

        var response = mockMvc.perform(post("/api/empleados")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sueldo").value(650000))
                .andReturn();

        var id = objectMapper.readTree(response.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/empleados/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sueldo").value(650000));
    }

    @Test
    void registrarEmpleado_conRolVendedor_deberiaDevolver403() throws Exception {
        var tokenVendedor = tokenPara("v_" + UUID.randomUUID().toString().substring(0, 8), "VENDEDOR");

        var body = objectMapper.writeValueAsString(Map.of(
                "username", "otro_" + UUID.randomUUID(),
                "nombre", "No", "apellido", "Deberia",
                "cargo", "X", "departamento", "Y",
                "fechaContratacion", "2026-01-01", "sueldo", 500000
        ));

        mockMvc.perform(post("/api/empleados")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void obtenerEmpleado_comoOtroEmpleado_noDeberiaVerSueldo() throws Exception {
        var tokenAdmin = tokenPara("admin2_" + UUID.randomUUID().toString().substring(0, 8), "ADMIN");
        var username = "emp2_" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "username", username,
                "nombre", "Maria", "apellido", "Lopez",
                "cargo", "Bodeguero", "departamento", "Bodega",
                "fechaContratacion", "2026-02-01", "sueldo", 700000
        ));

        var response = mockMvc.perform(post("/api/empleados")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        var id = objectMapper.readTree(response.getResponse().getContentAsString()).get("id").asLong();

        // Otro empleado (no admin, no el mismo username) consulta -- no debe ver sueldo
        var tokenOtro = tokenPara("otro_" + UUID.randomUUID().toString().substring(0, 8), "VENDEDOR");
        mockMvc.perform(get("/api/empleados/" + id)
                        .header("Authorization", "Bearer " + tokenOtro))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sueldo").doesNotExist());
    }

    @Test
    void marcarEntradaYSalida_flujoCompleto() throws Exception {
        var tokenAdmin = tokenPara("admin3_" + UUID.randomUUID().toString().substring(0, 8), "ADMIN");
        var username = "emp3_" + UUID.randomUUID().toString().substring(0, 8);

        var body = objectMapper.writeValueAsString(Map.of(
                "username", username,
                "nombre", "Carlos", "apellido", "Ruiz",
                "cargo", "Vendedor", "departamento", "Ventas",
                "fechaContratacion", "2026-03-01", "sueldo", 600000
        ));
        mockMvc.perform(post("/api/empleados")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated());

        // El propio empleado marca su entrada (el token usa su username como subject)
        var tokenEmpleado = tokenPara(username, "VENDEDOR");

        mockMvc.perform(post("/api/asistencia/entrada")
                        .header("Authorization", "Bearer " + tokenEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horaSalida").doesNotExist());

        mockMvc.perform(post("/api/asistencia/salida")
                        .header("Authorization", "Bearer " + tokenEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horaSalida").exists());
    }
}