package com.rggt.pymes.customerservice.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    public DecodedJWT verificarToken(String tokenJWT) {
        try {
            var algoritmo = Algorithm.HMAC256(secret);
            return JWT.require(algoritmo)
                    .withIssuer("Api Bodega")
                    .withClaim("type", "access")
                    .build()
                    .verify(tokenJWT);
        } catch (JWTVerificationException exception) {
            throw new RuntimeException("Token JWT invalido o expirado!", exception);
        }
    }

    public String getSubject(String tokenJWT) {
        return verificarToken(tokenJWT).getSubject();
    }

    public String getRole(String tokenJWT) {
        return verificarToken(tokenJWT).getClaim("role").asString();
    }
}