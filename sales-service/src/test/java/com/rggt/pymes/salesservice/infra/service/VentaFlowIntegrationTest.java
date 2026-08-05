package com.rggt.pymes.salesservice;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rggt.pymes.salesservice.infra.client.InventoryClient;
import com.rggt.pymes.salesservice.infra.client.dto.ProductoInventarioDTO;
import org.junit.jupiter.api.BeforeEach;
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
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VentaFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Reemplaza el InventoryClient real por un mock -- así el test no depende
    // de que inventory-service esté corriendo, mismo criterio que TokenServiceTest.
    @MockBean
    private InventoryClient inventoryClient;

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

    @BeforeEach
    void mockearProductos() {
        // Simula que inventory-service responde con estos 2 productos,
        // con stock de sobra y precio real -- lo que el test espera que
        // termine reflejado en el total de la venta.
        when(inventoryClient.obtenerProducto(eq(1L), anyString()))
                .thenReturn(new ProductoInventarioDTO(1L, "Producto 1", "desc", "SKU-1",
                        BigDecimal.valueOf(1000), BigDecimal.valueOf(1500),
                        100, 5, "proveedor", true, 1L, "Categoria test"));

        when(inventoryClient.obtenerProducto(eq(2L), anyString()))
                .thenReturn(new ProductoInventarioDTO(2L, "Producto 2", "desc", "SKU-2",
                        BigDecimal.valueOf(2000), BigDecimal.valueOf(3000),
                        100, 5, "proveedor", true, 1L, "Categoria test"));
        // registrarSalida/registrarEntrada son void -- Mockito ya hace que
        // "no hagan nada" por defecto, no hace falta configurarlos.
    }

    @Test
    void flujoCompleto_crearVenta_obtenerla_completarla() throws Exception {
        var tokenVendedor = tokenPara("VENDEDOR");

        var ventaBody = objectMapper.writeValueAsString(Map.of(
                "items", List.of(
                        Map.of("productoId", 1, "cantidad", 2, "precioUnitario", 1500),
                        Map.of("productoId", 2, "cantidad", 1, "precioUnitario", 3000)
                )
        ));

        var ventaResponse = mockMvc.perform(post("/api/ventas")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(ventaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.total").value(6000))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andReturn();

        var ventaId = objectMapper.readTree(ventaResponse.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(get("/api/ventas/" + ventaId)
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2));

        var estadoBody = objectMapper.writeValueAsString(Map.of("estado", "COMPLETADA"));

        mockMvc.perform(patch("/api/ventas/" + ventaId + "/estado")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(estadoBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETADA"));
    }

    @Test
    void crearVenta_conRolEmpleado_deberiaDevolver403() throws Exception {
        var tokenEmpleado = tokenPara("EMPLEADO");

        var ventaBody = objectMapper.writeValueAsString(Map.of(
                "items", List.of(Map.of("productoId", 1, "cantidad", 1, "precioUnitario", 1000))
        ));

        mockMvc.perform(post("/api/ventas")
                        .header("Authorization", "Bearer " + tokenEmpleado)
                        .contentType("application/json")
                        .content(ventaBody))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearVenta_sinItems_deberiaDevolver400() throws Exception {
        var tokenVendedor = tokenPara("VENDEDOR");

        var ventaBody = objectMapper.writeValueAsString(Map.of("items", List.of()));

        mockMvc.perform(post("/api/ventas")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(ventaBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cambiarEstado_deVentaAnulada_deberiaFallar() throws Exception {
        var tokenVendedor = tokenPara("VENDEDOR");

        var ventaBody = objectMapper.writeValueAsString(Map.of(
                "items", List.of(Map.of("productoId", 1, "cantidad", 1, "precioUnitario", 1000))
        ));
        var ventaResponse = mockMvc.perform(post("/api/ventas")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(ventaBody))
                .andExpect(status().isCreated())
                .andReturn();
        var ventaId = objectMapper.readTree(ventaResponse.getResponse().getContentAsString())
                .get("id").asLong();

        var anularBody = objectMapper.writeValueAsString(Map.of("estado", "ANULADA"));
        mockMvc.perform(patch("/api/ventas/" + ventaId + "/estado")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(anularBody))
                .andExpect(status().isOk());

        var completarBody = objectMapper.writeValueAsString(Map.of("estado", "COMPLETADA"));
        mockMvc.perform(patch("/api/ventas/" + ventaId + "/estado")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType("application/json")
                        .content(completarBody))
                .andExpect(status().isConflict());
    }
}