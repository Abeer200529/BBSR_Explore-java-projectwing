package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.ColumnDefault;
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
    @Column(name = "username", nullable = false,
            unique = true, length = 100)
    private String username;
    @Column(name = "email", nullable = false,
            unique = true, length = 255)
    private String email;
    @Column(name = "password_hash", nullable = false,
            length = 255)
    private String passwordHash;
    @Column(name = "full_name", length = 150)
    private String fullName;
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at",
            insertable = false, updatable = false)
    private LocalDateTime updatedAt;
    @ColumnDefault("true")
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;
    // Default constructor
    public User() {
    }
    // Getters and setters
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public Role getRole() {
        return role;
    }
    public void setRole(Role role) {
        this.role = role;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    public LocalDateTime getDeactivatedAt() {
        return deactivatedAt;
    }
    public void setDeactivatedAt(LocalDateTime deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }
}