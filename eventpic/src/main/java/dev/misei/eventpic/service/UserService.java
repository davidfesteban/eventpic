package dev.misei.eventpic.service;

import dev.misei.eventpic.model.User;
import dev.misei.eventpic.repository.UserRepository;
import dev.misei.eventpic.security.JwtService;
import dev.misei.eventpic.service.GoogleTokenVerifier.VerifiedGoogleToken;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public User upsertFromGoogle(VerifiedGoogleToken token) {
        Optional<User> existing = userRepository.findByProviderAndProviderId("google", token.getSubject());
        User user;
        if (existing.isPresent()) {
            user = existing.get();
            user.setEmail(token.getEmail());
            user.setName(token.getName());
            user.setPictureUrl(token.getPicture());
            user.setUpdatedAt(Instant.now());
        } else {
            user = User.builder()
                    .provider("google")
                    .providerId(token.getSubject())
                    .email(token.getEmail())
                    .name(token.getName())
                    .pictureUrl(token.getPicture())
                    .publicId(generatePublicId())
                    .tier("BASIC")
                    .type("regular")
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
        }
        return userRepository.save(user);
    }

    public String issueAccessTokenFor(User user) {
        // Roles: simple implementation. Owners/admin logic can be added later.
        var roles = java.util.List.of("USER");
        var extra = Map.<String, Object>of("name", user.getName(), "picture", user.getPictureUrl(), "tier", user.getTier());
        return jwtService.issueAccessToken(user.getId(), roles, extra);
    }

    private String generatePublicId() {
        // short random id for display (8 chars)
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
