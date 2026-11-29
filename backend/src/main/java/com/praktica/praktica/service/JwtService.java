package com.praktica.praktica.service;

import com.praktica.praktica.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Date;
import java.util.HexFormat;
import java.util.Objects;

@Service
public class JwtService {
    @Value("${JWT_SECRET}")
    private String secretKey;

    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().setSigningKey(getSignKey()).build()
                .parseClaimsJws(token).getBody();
    }

    public String generateToken(String username) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(username)
                .claim("purpose", "access")
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + Duration.ofHours(24).toMillis()))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        Claims claims = parseClaims(token);
        if (!"access".equals(claims.get("purpose", String.class))) {
            throw new IllegalArgumentException("Token de acceso inválido");
        }
        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        try {
            return "access".equals(parseClaims(token).get("purpose", String.class));
        } catch (Exception e) {
            return false;
        }
    }

    /** Token de recuperación válido 15 minutos, no autenticable como JWT de acceso. */
    public String generatePasswordResetToken(Usuario usuario) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(usuario.getEmail())
                .claim("purpose", "password-reset")
                .claim("passwordVersion", fingerprint(usuario.getContrasena()))
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + Duration.ofMinutes(15).toMillis()))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** El token queda invalidado cuando cambia el hash de la contraseña. */
    public String verifyPasswordResetToken(String token, Usuario usuario) {
        try {
            Claims claims = parseClaims(token);
            boolean valid = "password-reset".equals(claims.get("purpose", String.class))
                    && Objects.equals(usuario.getEmail(), claims.getSubject())
                    && Objects.equals(fingerprint(usuario.getContrasena()), claims.get("passwordVersion", String.class));
            if (!valid) throw new IllegalArgumentException("Enlace de recuperación inválido o expirado");
            return claims.getSubject();
        } catch (Exception e) {
            throw new IllegalArgumentException("Enlace de recuperación inválido o expirado");
        }
    }

    /** No verifica la identidad; solo extrae el correo para recuperar el usuario antes de validar. */
    public String passwordResetSubject(String token) {
        try {
            Claims claims = parseClaims(token);
            if (!"password-reset".equals(claims.get("purpose", String.class))) {
                throw new IllegalArgumentException("Tipo de token inválido");
            }
            return claims.getSubject();
        } catch (Exception e) {
            throw new IllegalArgumentException("Enlace de recuperación inválido o expirado");
        }
    }

    private static String fingerprint(String bcryptHash) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(bcryptHash.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
