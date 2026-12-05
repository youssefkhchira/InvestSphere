package com.investsphere.identity.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "app_users")
public class AppUser {
    @Id private UUID id;
    @Column(nullable=false, unique=true, length=254) private String email;
    @Column(name="password_hash", nullable=false, length=100) private String passwordHash;
    @Column(name="full_name", nullable=false, length=160) private String fullName;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private UserRole role;
    @Column(nullable=false) private boolean enabled;
    @Column(name="created_at", nullable=false) private Instant createdAt;

    protected AppUser() {}
    public AppUser(String email, String passwordHash, String fullName) {
        this.id=UUID.randomUUID(); this.email=email; this.passwordHash=passwordHash; this.fullName=fullName;
        this.role=UserRole.INVESTOR; this.enabled=true; this.createdAt=Instant.now();
    }
    public AppUser(String email, String passwordHash, String fullName, UserRole role) {
        this(email, passwordHash, fullName);
        this.role = role;
    }
    public UUID getId(){return id;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
    public String getFullName(){return fullName;} public UserRole getRole(){return role;} public boolean isEnabled(){return enabled;}
}
