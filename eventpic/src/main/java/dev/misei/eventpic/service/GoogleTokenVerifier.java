package dev.misei.eventpic.service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.util.DefaultResourceRetriever;
import com.nimbusds.jose.util.Resource;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URL;
import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Minimal Google ID token verifier using Nimbus JWK fetching.
 * - Fetches Google OAuth2 JWKs and caches them for 1 hour.
 * - Verifies signature and basic claims (exp, iss, aud).
 */
@Service
public class GoogleTokenVerifier {

    private final String googleClientId;
    private final URL jwksUrl;
    private final DefaultResourceRetriever resourceRetriever;

    // cached JWK set and expiry
    private final AtomicReference<CachedJwk> cached = new AtomicReference<>();

    public GoogleTokenVerifier(
            @Value("${GOOGLE_CLIENT_ID:}") String googleClientId
    ) throws MalformedURLException {
        this.googleClientId = googleClientId;
        this.jwksUrl = new URL("https://www.googleapis.com/oauth2/v3/certs");
        this.resourceRetriever = new DefaultResourceRetriever(2000, 2000); // timeouts
    }

    public VerifiedGoogleToken verify(String idToken) throws Exception {
        SignedJWT jwt = SignedJWT.parse(idToken);
        JWSHeader hdr = jwt.getHeader();
        String kid = hdr.getKeyID();

        JWKSet jwkSet = getJwkSet();
        JWK jwk = jwkSet.getKeyByKeyId(kid);
        if (jwk == null) {
            throw new IllegalStateException("No JWK found for kid: " + kid);
        }
        if (!(jwk instanceof RSAKey)) {
            throw new IllegalStateException("Unsupported key type: " + jwk.getKeyType());
        }
        RSAKey rsa = (RSAKey) jwk;
        RSAPublicKey pub = rsa.toRSAPublicKey();
        RSASSAVerifier verifier = new RSASSAVerifier(pub);

        boolean validSig;
        try {
            validSig = jwt.verify(verifier);
        } catch (JOSEException e) {
            throw new IllegalStateException("Signature verification failed: " + e.getMessage(), e);
        }
        if (!validSig) {
            throw new IllegalStateException("Invalid token signature");
        }

        var claims = jwt.getJWTClaimsSet();
        Date exp = claims.getExpirationTime();
        if (exp == null || exp.before(Date.from(Instant.now()))) {
            throw new IllegalStateException("Token expired");
        }

        String iss = claims.getIssuer();
        if (!"https://accounts.google.com".equals(iss) && !"accounts.google.com".equals(iss)) {
            throw new IllegalStateException("Invalid issuer: " + iss);
        }

        // Validate audience if configured
        if (googleClientId != null && !googleClientId.isBlank()) {
            List<String> aud = claims.getAudience();
            if (aud == null || !aud.contains(googleClientId)) {
                throw new IllegalStateException("Invalid audience");
            }
        }

        String sub = claims.getSubject();
        String email = claims.getStringClaim("email");
        Boolean emailVerified = claims.getBooleanClaim("email_verified");
        String name = claims.getStringClaim("name");
        String picture = claims.getStringClaim("picture");

        VerifiedGoogleToken token = new VerifiedGoogleToken();
        token.setSubject(sub);
        token.setEmail(email);
        token.setEmailVerified(emailVerified != null && emailVerified);
        token.setName(name);
        token.setPicture(picture);
        token.setClaims(claims.getClaims());
        return token;
    }

    private JWKSet getJwkSet() throws Exception {
        CachedJwk c = cached.get();
        if (c != null && c.getExpiryEpochSeconds() > Instant.now().getEpochSecond()) {
            return c.getJwkSet();
        }
        // refresh
        Resource res = resourceRetriever.retrieveResource(jwksUrl);
        String jwksJson = res.getContent();
        JWKSet set = JWKSet.parse(jwksJson);
        long expiry = Instant.now().getEpochSecond() + 3600; // 1 hour cache
        cached.set(new CachedJwk(set, expiry));
        return set;
    }

    private static class CachedJwk {
        private final JWKSet jwkSet;
        private final long expiryEpochSeconds;
        public CachedJwk(JWKSet jwkSet, long expiryEpochSeconds) {
            this.jwkSet = jwkSet;
            this.expiryEpochSeconds = expiryEpochSeconds;
        }
        public JWKSet getJwkSet() { return jwkSet; }
        public long getExpiryEpochSeconds() { return expiryEpochSeconds; }
    }

    public static class VerifiedGoogleToken {
        private String subject;
        private String email;
        private boolean emailVerified;
        private String name;
        private String picture;
        private Map<String, Object> claims;

        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public boolean isEmailVerified() { return emailVerified; }
        public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPicture() { return picture; }
        public void setPicture(String picture) { this.picture = picture; }
        public Map<String, Object> getClaims() { return claims; }
        public void setClaims(Map<String, Object> claims) { this.claims = claims; }
    }
}
