package dev.misei.eventpic.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    private final SecretKey key;
    private final String issuer;
    private final long accessTtlSeconds;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.issuer:eventpic}") String issuer,
            @Value("${app.jwt.access-ttl-seconds:3600}") long accessTtlSeconds
    ) {
        // Accept raw or base64-encoded secret
        SecretKey tmp;
        try {
            tmp = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        } catch (IllegalArgumentException ex) {
            tmp = Keys.hmacShaKeyFor(secret.getBytes());
        }
        this.key = tmp;
        this.issuer = issuer;
        this.accessTtlSeconds = accessTtlSeconds;
    }

    public String issueAccessToken(String subject, List<String> roles, Map<String, Object> extraClaims) {
        Instant now = Instant.now();
        var builder = Jwts.builder()
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTtlSeconds)))
                .subject(subject)
                .signWith(key);

        if (roles != null) {
            builder.claim("roles", roles);
        }
        if (extraClaims != null) {
            for (var e : extraClaims.entrySet()) {
                builder.claim(e.getKey(), e.getValue());
            }
        }
        return builder.compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
