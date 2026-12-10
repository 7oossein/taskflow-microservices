package com.taskflow.authservice.service;

import com.taskflow.authservice.entity.Utilisateur;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String genererToken(Utilisateur utilisateur) {

        Date maintenant = new Date();

        Date expirationDate = new Date(
                maintenant.getTime() + expiration
        );

        return Jwts.builder()
                .subject(utilisateur.getUsername())
                .claim("role", utilisateur.getRole())
                .issuedAt(maintenant)
                .expiration(expirationDate)
                .signWith(getSigningKey())
                .compact();
    }
    public String extraireUsername(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    public String genererTokenService() {
        Date maintenant = new Date();

        Date expirationDate = new Date(
                maintenant.getTime() + 60000
        );

        return Jwts.builder()
                .subject("auth-service")
                .claim("role", "SERVICE")
                .issuedAt(maintenant)
                .expiration(expirationDate)
                .signWith(getSigningKey())
                .compact();
    }
}