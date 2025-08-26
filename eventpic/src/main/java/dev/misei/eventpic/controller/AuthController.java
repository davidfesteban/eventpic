package dev.misei.eventpic.controller;

import dev.misei.eventpic.model.User;
import dev.misei.eventpic.service.GoogleTokenVerifier;
import dev.misei.eventpic.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final GoogleTokenVerifier googleTokenVerifier;
    private final UserService userService;

    public AuthController(GoogleTokenVerifier googleTokenVerifier, UserService userService) {
        this.googleTokenVerifier = googleTokenVerifier;
        this.userService = userService;
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleAuth(@RequestBody Map<String, String> body) {
        String idToken = body.get("idToken");
        if (idToken == null || idToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "idToken required"));
        }

        try {
            GoogleTokenVerifier.VerifiedGoogleToken verified = googleTokenVerifier.verify(idToken);
            User user = userService.upsertFromGoogle(verified);
            String accessToken = userService.issueAccessTokenFor(user);

            return ResponseEntity.ok(Map.of(
                    "accessToken", accessToken,
                    "user", Map.of(
                            "id", user.getId(),
                            "publicId", user.getPublicId(),
                            "name", user.getName(),
                            "email", user.getEmail(),
                            "picture", user.getPictureUrl(),
                            "tier", user.getTier()
                    )
            ));
        } catch (Exception ex) {
            return ResponseEntity.status(401).body(Map.of("error", "invalid_token", "message", ex.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestAttribute(value = "jwt.claims", required = false) Object claimsAttr) {
        if (claimsAttr == null) {
            return ResponseEntity.status(401).body(Map.of("error", "unauthorized"));
        }
        // claims were attached in JwtAuthFilter; return them for convenience
        return ResponseEntity.ok(Map.of("claims", claimsAttr));
    }
}
