package com.example.revame.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtServicio {

    @Value("${jwt.secret}")
    private String claveSecreta;

    @Value("${jwt.expiracion}")
    private long expiracion;

    private SecretKey obtenerClave() {
        byte[] bytesClave = Decoders.BASE64.decode(claveSecreta);
        return Keys.hmacShaKeyFor(bytesClave);
    }

    public String generarToken(String email) {

        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(
                    System.currentTimeMillis() + expiracion
                ))
                .signWith(obtenerClave())
                .compact();
    }

    private Claims obtenerClaims(String token) {

        return Jwts.parser()
                .verifyWith(obtenerClave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String obtenerEmail(String token) {
        return obtenerClaims(token).getSubject();
    }

    public Date obtenerExpiracion(String token) {
        return obtenerClaims(token).getExpiration();
    }

    public boolean tokenExpirado(String token) {
        return obtenerExpiracion(token).before(new Date());
    }

    public boolean validarToken(String token, String email) {

        try {
            return obtenerEmail(token).equals(email)
                    && !tokenExpirado(token);

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
