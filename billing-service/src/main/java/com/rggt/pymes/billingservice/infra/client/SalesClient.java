package com.rggt.pymes.billingservice.infra.client;

import com.rggt.pymes.billingservice.infra.client.dto.VentaDTO;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class SalesClient {

    private final WebClient webClient;

    public SalesClient(WebClient.Builder builder, @Value("${sales.service.url}") String salesUrl) {
        this.webClient = builder.baseUrl(salesUrl).build();
    }

    // Trae la venta real desde sales-service -- billing-service nunca
    // confía en datos de venta que le manden directo en el request.
    public VentaDTO obtenerVenta(Long ventaId, String token) {
        try {
            return webClient.get()
                    .uri("/api/ventas/{id}", ventaId)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToMono(VentaDTO.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            throw new ValidationException("La venta " + ventaId + " no existe");
        } catch (WebClientResponseException e) {
            throw new ValidationException("No se pudo obtener la venta " + ventaId + " desde sales-service");
        }
    }
}