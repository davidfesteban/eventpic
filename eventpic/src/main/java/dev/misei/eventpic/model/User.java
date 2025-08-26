package dev.misei.eventpic.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {
    @Id
    private String id;

    @Indexed(unique = true, sparse = true)
    private String email;

    private String name;
    private String pictureUrl;

    // OAuth provider (google, apple, etc.)
    private String provider;
    // Provider subject id
    @Indexed
    private String providerId;

    // public short id/hash shown to user
    @Indexed(unique = true)
    private String publicId;

    // role/tier: BASIC, EXTENDED_ADS, PREMIUM, PAYG
    private String tier;

    // account type: regular or guest
    private String type;

    // guest expiry if type=guest
    private Instant expiresAt;

    private Instant createdAt;
    private Instant updatedAt;
}
