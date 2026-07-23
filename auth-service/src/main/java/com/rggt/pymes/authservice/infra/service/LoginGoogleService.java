package com.rggt.pymes.authservice.infra.service;

import com.auth0.jwt.JWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class LoginGoogleService {

    @Value("${google.oauth.client.secret}")
    private String clientSecret;

    @Value("${google.oauth.client.id}")
    private String clientId;

    @Value("${google.oauth.redirect.uri}")
    private String redirectUri;

    private final RestClient restClient;

    public LoginGoogleService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public String generarUrl() {
        String scope = "openid email profile";
        return "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + urlEncode(clientId)
                + "&redirect_uri=" + urlEncode(redirectUri)
                + "&response_type=code"
                + "&scope=" + urlEncode(scope)
                + "&access_type=offline"
                + "&prompt=consent";
    }

    private String obtenerToken(String code) {
        var body = new LinkedMultiValueMap<String, String>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("redirect_uri", redirectUri);
        body.add("grant_type", "authorization_code");

        Map respuesta = this.restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        System.out.println("Respuesta de Google: " + respuesta);

        if (respuesta == null || respuesta.get("id_token") == null) {
            throw new IllegalStateException("Google no devolvió id_token: " + respuesta);
        }

        return respuesta.get("id_token").toString();
    }

    public String obtenerEmail(String code) {
        var idToken = this.obtenerToken(code);
        System.out.println("ID Token recibido = " + idToken);
        var jwtDecodificado = JWT.decode(idToken);
        System.out.println("Declaraciones devueltas por Google: " + jwtDecodificado.getClaims());
        String email = jwtDecodificado.getClaim("email").asString();
        if (email == null || email.isBlank()) {
            throw new IllegalStateException("No se pudo obtener el email desde el id_token");
        }
        return email;
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    // Nuevo: además del email, devuelve nombre y apellido que vienen en el id_token de Google
    public record DatosGoogle(String email, String nombre, String apellido) {}

    public DatosGoogle obtenerDatosGoogle(String code) {
        var idToken = this.obtenerToken(code);
        var jwtDecodificado = JWT.decode(idToken);

        String email = jwtDecodificado.getClaim("email").asString();
        String nombre = jwtDecodificado.getClaim("given_name").asString();
        String apellido = jwtDecodificado.getClaim("family_name").asString();

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("No se pudo obtener el email desde el id_token");
        }
        return new DatosGoogle(email, nombre, apellido);
    }
}