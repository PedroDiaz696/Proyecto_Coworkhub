package com.campuslands.coworkhub.security;

import com.campuslands.coworkhub.persistence.entity.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

//crea el token JWT: un texto firmado que dice quien es el usuario y su rol
@Component
public class JwtService {

    private final JwtEncoder encoder;
    private final Clock clock;
    private final Duration expiration;

    public JwtService(JwtEncoder encoder, Clock clock,
                      @Value("${coworkhub.jwt.expiration-minutes}") long minutes) {
        this.encoder = encoder;
        this.clock = clock;
        this.expiration = Duration.ofMinutes(minutes);
    }

    public String createToken(UserAccount account) {
        Instant now = Instant.now(clock);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(account.getUsername())
                .claim("role", account.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long expirationSeconds() {
        return expiration.toSeconds();
    }
}
