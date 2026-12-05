package com.investsphere.identity.application;

import com.investsphere.identity.domain.AppUser;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final String issuer;
    private final long ttlSeconds;
    public TokenService(JwtEncoder encoder, @Value("${app.security.jwt.issuer}") String issuer,
                        @Value("${app.security.jwt.access-token-ttl}") java.time.Duration ttl) {
        this.encoder=encoder; this.issuer=issuer; this.ttlSeconds=ttl.toSeconds();
    }
    public String issueAccessToken(AppUser user) {
        Instant now=Instant.now();
        JwtClaimsSet claims=JwtClaimsSet.builder().issuer(issuer).issuedAt(now).expiresAt(now.plusSeconds(ttlSeconds))
            .subject(user.getEmail()).claim("uid", user.getId().toString()).claim("roles", List.of(user.getRole().name())).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
