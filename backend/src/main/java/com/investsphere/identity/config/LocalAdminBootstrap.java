package com.investsphere.identity.config;

import com.investsphere.identity.domain.AppUser;
import com.investsphere.identity.domain.UserRole;
import com.investsphere.identity.infrastructure.UserRepository;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("local")
public class LocalAdminBootstrap implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public LocalAdminBootstrap(UserRepository users, PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.super-admin.email:}") String email,
            @Value("${app.bootstrap.super-admin.password:}") String password,
            @Value("${app.bootstrap.super-admin.full-name:Local Super Administrator}") String fullName) {
        this.users = users; this.passwordEncoder = passwordEncoder; this.email = email; this.password = password; this.fullName = fullName;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) return;
        if (email.isBlank() || password.length() < 16)
            throw new IllegalStateException("Set both BOOTSTRAP_SUPER_ADMIN_EMAIL and a 16+ character BOOTSTRAP_SUPER_ADMIN_PASSWORD, or leave both unset");
        if (users.existsByEmailIgnoreCase(email)) return;
        users.save(new AppUser(email.trim().toLowerCase(Locale.ROOT), passwordEncoder.encode(password), fullName, UserRole.SUPER_ADMIN));
    }
}
