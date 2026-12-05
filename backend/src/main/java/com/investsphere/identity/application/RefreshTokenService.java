package com.investsphere.identity.application;

import com.investsphere.identity.domain.AppUser;
import com.investsphere.identity.domain.RefreshToken;
import com.investsphere.identity.infrastructure.RefreshTokenRepository;
import com.investsphere.identity.infrastructure.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository tokens;
    private final UserRepository users;
    private final Duration ttl;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository tokens, UserRepository users,
            @Value("${app.security.jwt.refresh-token-ttl:PT720H}") Duration ttl) {
        this.tokens = tokens; this.users = users; this.ttl = ttl;
    }

    @Transactional
    public IssuedRefreshToken issue(AppUser user) {
        String raw = randomToken();
        tokens.save(new RefreshToken(user.getId(), hash(raw), Instant.now().plus(ttl)));
        return new IssuedRefreshToken(raw, user);
    }

    @Transactional
    public IssuedRefreshToken rotate(String rawToken) {
        RefreshToken current = tokens.findByHashForUpdate(hash(rawToken))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (!current.isUsable(Instant.now()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired or revoked");
        AppUser user = users.findById(current.getUserId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!user.isEnabled()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is disabled");
        String replacement = randomToken();
        RefreshToken next = tokens.save(new RefreshToken(user.getId(), hash(replacement), Instant.now().plus(ttl)));
        current.revoke(next.getId());
        return new IssuedRefreshToken(replacement, user);
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        tokens.findByHashForUpdate(hash(rawToken)).ifPresent(token -> {
            if (token.isUsable(Instant.now())) token.revoke(null);
        });
    }

    private String randomToken() {
        byte[] bytes = new byte[48]; random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    private String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception exception) { throw new IllegalStateException("SHA-256 is unavailable", exception); }
    }
    public record IssuedRefreshToken(String value, AppUser user) {}
}
