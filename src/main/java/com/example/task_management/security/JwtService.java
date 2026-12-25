package com.example.task_management.security;

import com.example.task_management.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    public static final long TOKEN_TTL_SECONDS = 900;
    private final SecretKey key;
    private final String issuer;

    public JwtService(@Value("${app.jwt.secret-base64}") String secret,
                      @Value("${app.jwt.issuer:task-management}") String issuer) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.issuer = issuer;
    }

    public String issueToken(Integer userId, Role role, Instant now) {
        Date issuedAt = Date.from(now);
        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role.name())
                .issuer(issuer)
                .issuedAt(issuedAt)
                .expiration(Date.from(now.plusSeconds(TOKEN_TTL_SECONDS)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        var parsed = Jwts.parser().verifyWith(key).requireIssuer(issuer).build()
                .parseSignedClaims(token);
        if (!"HS256".equals(parsed.getHeader().getAlgorithm())) {
            throw new IllegalArgumentException("Unsupported token algorithm");
        }
        Claims claims = parsed.getPayload();
        if (claims.getExpiration() == null || claims.getSubject() == null) {
            throw new IllegalArgumentException("Required token claims are missing");
        }
        return claims;
    }
}
