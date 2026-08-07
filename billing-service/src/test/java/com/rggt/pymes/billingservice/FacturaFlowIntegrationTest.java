package com.rggt.pymes.billingservice;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rggt.pymes.billingservice.infra.client.SalesClient;
import com.rggt.pymes.billingservice.infra.client.dto.DetalleVentaDTO;
import com.rggt.pymes.billingservice.infra.client.dto.VentaDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FacturaFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Mockeamos sales-service (igual que hicimos con inventory-service en
    // sales-service) -- el test no depende de que ese servicio esté corriendo.
    @MockBean
    private SalesClient salesClient;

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
    void generarFactura_deVentaCompletada_deberiaCrearla() throws Exception {
        var token = tokenPara("VENDEDOR");

        var venta = new VentaDTO(1L, "vendedor1", LocalDateTime.now(), "COMPLETADA",
                BigDecimal.valueOf(6000),
                List.of(new DetalleVentaDTO(1L, 2, BigDecimal.valueOf(1500), BigDecimal.valueOf(3000)),
                        new DetalleVentaDTO(2L, 1, BigDecimal.valueOf(3000), BigDecimal.valueOf(3000))));

        when(salesClient.obtenerVenta(anyLong(), anyString())).thenReturn(venta);

        var body = objectMapper.writeValueAsString(Map.of("ventaId", 1));

        mockMvc.perform(post("/api/facturas")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(6000))
                .andExpect(jsonPath("$.iva").value(1140)) // 6000 * 0.19
                .andExpect(jsonPath("$.total").value(7140))
                .andExpect(jsonPath("$.urlPdf").exists());
    }

    @Test
    void generarFactura_deVentaNoCompletada_deberiaFallar() throws Exception {
        var token = tokenPara("VENDEDOR");

        var venta = new VentaDTO(2L, "vendedor1", LocalDateTime.now(), "PENDIENTE",
                BigDecimal.valueOf(1000), List.of());

        when(salesClient.obtenerVenta(anyLong(), anyString())).thenReturn(venta);

        var body = objectMapper.writeValueAsString(Map.of("ventaId", 2));

        mockMvc.perform(post("/api/facturas")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void generarFactura_duplicada_deberiaFallar() throws Exception {
        var token = tokenPara("VENDEDOR");

        var venta = new VentaDTO(3L, "vendedor1", LocalDateTime.now(), "COMPLETADA",
                BigDecimal.valueOf(1000), List.of());

        when(salesClient.obtenerVenta(anyLong(), anyString())).thenReturn(venta);

        var body = objectMapper.writeValueAsString(Map.of("ventaId", 3));

        mockMvc.perform(post("/api/facturas")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/facturas")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void generarFactura_conRolEmpleado_deberiaDevolver403() throws Exception {
        var token = tokenPara("EMPLEADO");

        var body = objectMapper.writeValueAsString(Map.of("ventaId", 4));

        mockMvc.perform(post("/api/facturas")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isForbidden());
    }
}