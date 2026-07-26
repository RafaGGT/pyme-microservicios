package com.rggt.pymes.inventoryservice;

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
class ProductoFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${api.security.token.secret}")
    private String secret;

    // Construye un token como lo haría auth-service, firmado con el mismo
    // secreto que usa este servicio en su application.properties de test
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
    void flujoCompleto_crearCategoria_crearProducto_registrarMovimiento() throws Exception {
        var tokenAdmin = tokenPara("ADMIN");

        // 1. Crear categoría
        var categoriaBody = objectMapper.writeValueAsString(Map.of(
                "nombre", "Categoria_" + UUID.randomUUID().toString().substring(0, 8),
                "descripcion", "Categoria de prueba"
        ));

        var categoriaResponse = mockMvc.perform(post("/api/categorias")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(categoriaBody))
                .andExpect(status().isCreated())
                .andReturn();

        var categoriaId = objectMapper.readTree(categoriaResponse.getResponse().getContentAsString())
                .get("id").asLong();

        // 2. Crear producto en esa categoría
        var sku = "SKU_" + UUID.randomUUID().toString().substring(0, 8);
        var productoBody = objectMapper.writeValueAsString(Map.of(
                "nombre", "Producto de prueba",
                "descripcion", "Descripcion",
                "sku", sku,
                "precioCosto", 1000,
                "precioVenta", 1500,
                "stockMinimo", 5,
                "proveedor", "Proveedor test",
                "categoriaId", categoriaId
        ));

        var productoResponse = mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(productoBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stockActual").value(0)) // arranca en 0, como diseñamos
                .andReturn();

        var productoId = objectMapper.readTree(productoResponse.getResponse().getContentAsString())
                .get("id").asLong();

        // 3. Registrar entrada de stock
        var movimientoBody = objectMapper.writeValueAsString(Map.of(
                "productoId", productoId,
                "tipo", "ENTRADA",
                "cantidad", 50
        ));

        mockMvc.perform(post("/api/movimientos-stock")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(movimientoBody))
                .andExpect(status().isOk());

        // 4. El producto ahora debe reflejar el nuevo stock
        mockMvc.perform(get("/api/productos/" + productoId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockActual").value(50));
    }

    @Test
    void crearCategoria_conRolEmpleado_deberiaDevolver403() throws Exception {
        var tokenEmpleado = tokenPara("EMPLEADO");

        var body = objectMapper.writeValueAsString(Map.of(
                "nombre", "No debería crearse",
                "descripcion", ""
        ));

        mockMvc.perform(post("/api/categorias")
                        .header("Authorization", "Bearer " + tokenEmpleado)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarSalida_conStockInsuficiente_deberiaFallar() throws Exception {
        var tokenAdmin = tokenPara("ADMIN");

        var categoriaBody = objectMapper.writeValueAsString(Map.of(
                "nombre", "Categoria_" + UUID.randomUUID().toString().substring(0, 8),
                "descripcion", ""
        ));
        var categoriaResponse = mockMvc.perform(post("/api/categorias")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(categoriaBody))
                .andExpect(status().isCreated())
                .andReturn();
        var categoriaId = objectMapper.readTree(categoriaResponse.getResponse().getContentAsString())
                .get("id").asLong();

        var productoBody = objectMapper.writeValueAsString(Map.of(
                "nombre", "Producto sin stock",
                "descripcion", "",
                "sku", "SKU_" + UUID.randomUUID().toString().substring(0, 8),
                "precioCosto", 1000,
                "precioVenta", 1500,
                "stockMinimo", 5,
                "proveedor", "",
                "categoriaId", categoriaId
        ));
        var productoResponse = mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(productoBody))
                .andExpect(status().isCreated())
                .andReturn();
        var productoId = objectMapper.readTree(productoResponse.getResponse().getContentAsString())
                .get("id").asLong();

        // El producto tiene 0 de stock -- intentar sacar 10 debe fallar
        var salidaBody = objectMapper.writeValueAsString(Map.of(
                "productoId", productoId,
                "tipo", "SALIDA",
                "cantidad", 10
        ));

        mockMvc.perform(post("/api/movimientos-stock")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType("application/json")
                        .content(salidaBody))
                .andExpect(status().isConflict()); // ValidationException -> 409 en tu GlobalExceptionHandler
    }
}