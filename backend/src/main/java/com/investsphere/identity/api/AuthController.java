package com.investsphere.identity.api;

import com.investsphere.identity.application.RefreshTokenService;
import com.investsphere.identity.application.TokenService;
import com.investsphere.identity.domain.AppUser;
import com.investsphere.identity.domain.UserRole;
import com.investsphere.identity.infrastructure.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokens;
    private final RefreshTokenService refreshTokens;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, TokenService tokens, RefreshTokenService refreshTokens) {
        this.users = users; this.passwordEncoder = passwordEncoder; this.authenticationManager = authenticationManager;
        this.tokens = tokens; this.refreshTokens = refreshTokens;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        UserRole role = request.accountType() == null ? UserRole.INVESTOR : request.accountType();
        if (role != UserRole.INVESTOR && role != UserRole.PROJECT_OWNER)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only investor or project-owner self-registration is allowed");
        AppUser user = users.save(new AppUser(email, passwordEncoder.encode(request.password()), request.fullName().trim(), role));
        return UserResponse.from(user);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        AppUser user = users.findByEmailIgnoreCase(email).orElseThrow();
        return response(user);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        RefreshTokenService.IssuedRefreshToken issued = refreshTokens.rotate(request.refreshToken());
        return response(issued.user(), issued.value());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody(required = false) RefreshRequest request) {
        if (request != null) refreshTokens.revoke(request.refreshToken());
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        AppUser user = users.findById(java.util.UUID.fromString(jwt.getClaimAsString("uid")))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return UserResponse.from(user);
    }

    private AuthResponse response(AppUser user) {
        RefreshTokenService.IssuedRefreshToken issued = refreshTokens.issue(user);
        return response(user, issued.value());
    }
    private AuthResponse response(AppUser user, String refreshToken) {
        return new AuthResponse(tokens.issueAccessToken(user), refreshToken, "Bearer", 900, UserResponse.from(user));
    }
    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    public record RegisterRequest(@Email @NotBlank String email, @NotBlank @Size(min = 12, max = 72) String password,
                                  @NotBlank @Size(max = 160) String fullName, UserRole accountType) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record UserResponse(String id, String email, String fullName, String role) {
        static UserResponse from(AppUser user) { return new UserResponse(user.getId().toString(), user.getEmail(), user.getFullName(), user.getRole().name()); }
    }
    public record AuthResponse(String accessToken, String refreshToken, String tokenType, int expiresIn, UserResponse user) {}
}
