package com.rggt.pymes.salesservice.infra.client;

import com.rggt.pymes.salesservice.infra.client.dto.ProductoInventarioDTO;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Component
public class InventoryClient {

    private final WebClient webClient;

    public InventoryClient(WebClient.Builder builder, @Value("${inventory.service.url}") String inventoryUrl) {
        this.webClient = builder.baseUrl(inventoryUrl).build();
    }

    // Trae el producto real desde inventory-service -- el precio y el stock
    // de acá son la fuente de verdad, nunca lo que mande el cliente.
    public ProductoInventarioDTO obtenerProducto(Long productoId, String token) {
        try {
            return webClient.get()
                    .uri("/api/productos/{id}", productoId)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToMono(ProductoInventarioDTO.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            throw new ValidationException("El producto " + productoId + " no existe en inventario");
        } catch (WebClientResponseException e) {
            throw new ValidationException("No se pudo verificar el producto " + productoId + " en inventario");
        }
    }

    // Descuenta stock real en inventory-service. Reenviamos el MISMO token
    // del usuario que hizo la venta -- inventory-service valida ese JWT como
    // si la request viniera directo de él (por eso agregamos VENDEDOR a los
    // roles permitidos en su MovimientoStockController).
    public void registrarSalida(Long productoId, int cantidad, String token) {
        try {
            webClient.post()
                    .uri("/api/movimientos-stock")
                    .header("Authorization", "Bearer " + token)
                    .bodyValue(Map.of("productoId", productoId, "tipo", "SALIDA", "cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException e) {
            throw new ValidationException("No se pudo descontar el stock del producto " + productoId + ": stock insuficiente o producto inválido");
        }
    }

    // Compensación: si una venta con varios items falla a mitad de camino,
    // revertimos el stock ya descontado de los items anteriores.
    public void registrarEntrada(Long productoId, int cantidad, String token) {
        try {
            webClient.post()
                    .uri("/api/movimientos-stock")
                    .header("Authorization", "Bearer " + token)
                    .bodyValue(Map.of("productoId", productoId, "tipo", "ENTRADA", "cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException e) {
            // Si hasta la compensación falla, lo dejamos registrado en el log --
            // en un sistema real, esto dispararía una alerta para revisión manual.
            System.out.println("ALERTA: no se pudo compensar el stock del producto " + productoId + ". Revisar manualmente.");
        }
    }
}