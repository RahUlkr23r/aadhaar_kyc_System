// package com.aadhaarkyc.application.model;

// import jakarta.persistence.*;
// import jakarta.validation.constraints.*;
// import lombok.*;
// import org.hibernate.annotations.CreationTimestamp;
// import org.hibernate.annotations.UpdateTimestamp;
// import org.springframework.security.core.GrantedAuthority;
// import org.springframework.security.core.authority.SimpleGrantedAuthority;
// import org.springframework.security.core.userdetails.UserDetails;

// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.*;
// import java.util.stream.Collectors;

// @Entity
// @Table(
//     name = "users",
//     uniqueConstraints = {
//         @UniqueConstraint(columnNames = "email"),
//         @UniqueConstraint(columnNames = "phone")
//     },
//     indexes = {
//         @Index(name = "idx_user_email", columnList = "email"),
//         @Index(name = "idx_user_phone", columnList = "phone"),
//         @Index(name = "idx_user_status", columnList = "status")
//     }
// )
// @Getter
// @Setter
// @Builder
// @NoArgsConstructor
// @AllArgsConstructor
// public class User implements UserDetails {

//     /* =========================
//        Primary Key
//        ========================= */
//     @Id
//     @GeneratedValue(strategy = GenerationType.UUID)
//     @Column(columnDefinition = "CHAR(36)")
//     private String id;

//     /* =========================
//        Basic Profile
//        ========================= */
//     @NotBlank
//     @Size(max = 100)
//     @Column(name = "full_name", nullable = false)
//     private String fullName;

//     @NotBlank
//     @Email
//     @Size(max = 100)
//     @Column(nullable = false, unique = true)
//     private String email;

//     @NotBlank
//     @Pattern(regexp = "^[6-9]\\d{9}$")
//     @Column(nullable = false, unique = true, length = 10)
//     private String phone;

//     /* =========================
//        Authentication
//        ========================= */
//     @NotBlank
//     @Size(min = 8)
//     @Column(nullable = false)
//     private String password; // hashed only

//     /* =========================
//        Personal Info
//        ========================= */
//     @Column(name = "date_of_birth")
//     private LocalDate dateOfBirth;

//     @Enumerated(EnumType.STRING)
//     @Column(length = 10)
//     private Gender gender;
// @ManyToOne(fetch = FetchType.LAZY)
// @JoinColumn(name = "role_id")
// private Role role;

//     @Column(columnDefinition = "TEXT")
//     private String address;

//     @Column(length = 100)
//     private String city;

//     @Column(length = 100)
//     private String state;

//     @Pattern(regexp = "^[1-9][0-9]{5}$")
//     @Column(length = 6)
//     private String pincode;

//     /* =========================
//        Account Status
//        ========================= */
//     @Enumerated(EnumType.STRING)
//     @Column(length = 20, nullable = false)
//     @Builder.Default
//     private UserStatus status = UserStatus.ACTIVE;

//     @Builder.Default
//     @Column(name = "email_verified", nullable = false)
//     private Boolean emailVerified = false;

//     @Builder.Default
//     @Column(name = "phone_verified", nullable = false)
//     private Boolean phoneVerified = false;

//     /* =========================
//        Login Security
//        ========================= */
//     @Column(name = "last_login")
//     private LocalDateTime lastLogin;

//     @Builder.Default
//     @Column(name = "failed_login_attempts", nullable = false)
//     private Integer failedLoginAttempts = 0;

//     @Column(name = "account_locked_until")
//     private LocalDateTime accountLockedUntil;

//     @Builder.Default
//     @Column(name = "two_factor_enabled", nullable = false)
//     private Boolean twoFactorEnabled = false;

//     @Column(name = "two_factor_secret")
//     private String twoFactorSecret;

//     /* =========================
//        Audit Timestamps
//        ========================= */
//     @CreationTimestamp
//     @Column(name = "created_at", nullable = false, updatable = false)
//     private LocalDateTime createdAt;

//     @UpdateTimestamp
//     @Column(name = "updated_at")
//     private LocalDateTime updatedAt;

//     /* =========================
//        Roles
//        ========================= */
//     @ManyToMany(fetch = FetchType.EAGER)
//     @JoinTable(
//         name = "user_roles",
//         joinColumns = @JoinColumn(name = "user_id"),
//         inverseJoinColumns = @JoinColumn(name = "role_id"),
//         foreignKey = @ForeignKey(name = "fk_user_roles_user"),
//         inverseForeignKey = @ForeignKey(name = "fk_user_roles_role")
//     )
//     @Builder.Default
//     private Set<Role> roles = new HashSet<>();

//     /* =========================
//        KYC & OTP Relations
//        ========================= */
//     @OneToMany(mappedBy = "user", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
//     @Builder.Default
//     private Set<Otp> otps = new HashSet<>();

//     /* =========================
//        Spring Security Overrides
//        ========================= */
//     @Override
//     public Collection<? extends GrantedAuthority> getAuthorities() {
//         return roles.stream()
//             .map(role -> new SimpleGrantedAuthority(role.getName().name()))
//             .collect(Collectors.toSet());
//     }

//     @Override
//     public String getUsername() {
//         return email;
//     }

//     @Override
//     public boolean isAccountNonExpired() {
//         return status != UserStatus.DELETED;
//     }

//     @Override
//     public boolean isAccountNonLocked() {
//         return status != UserStatus.LOCKED &&
//                (accountLockedUntil == null || accountLockedUntil.isBefore(LocalDateTime.now()));
//     }

//     @Override
//     public boolean isCredentialsNonExpired() {
//         return true;
//     }

//     @Override
//     public boolean isEnabled() {
//         return status == UserStatus.ACTIVE;
//     }

//     /* =========================
//        Enums
//        ========================= */
//     public enum Gender {
//         MALE, FEMALE, OTHER
//     }

//     public enum UserStatus {
//         ACTIVE,
//         INACTIVE,
//         SUSPENDED,
//         LOCKED,
//         DELETED
//     }
// }
package com.aadhaarkyc.application.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "users",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "email"),
        @UniqueConstraint(columnNames = "phone")
    },
    indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_phone", columnList = "phone"),
        @Index(name = "idx_user_status", columnList = "status")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    /* =========================
       PRIMARY KEY
       ========================= */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    /* =========================
       BASIC PROFILE
       ========================= */
    @NotBlank
    @Size(max = 100)
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 100)
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Pattern(regexp = "^[6-9]\\d{9}$")
    @Column(nullable = false, unique = true, length = 10)
    private String phone;

    /* =========================
       AUTHENTICATION
       ========================= */
    @NotBlank
    @Size(min = 8)
    @Column(nullable = false)
    private String password;

    /* =========================
       PERSONAL INFO
       ========================= */
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Gender gender;

    /* =========================
       ROLE (SINGLE ROLE – DB MATCH)
       ========================= */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /* =========================
       ADDRESS
       ========================= */
    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$")
    @Column(length = 6)
    private String pincode;

    /* =========================
       ACCOUNT STATUS
       ========================= */
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @Builder.Default
    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;

    @Builder.Default
    @Column(name = "phone_verified", nullable = false)
    private Boolean phoneVerified = false;

    /* =========================
       LOGIN SECURITY
       ========================= */
    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Builder.Default
    @Column(name = "failed_login_attempts", nullable = false)
    private Integer failedLoginAttempts = 0;

    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;

    @Builder.Default
    @Column(name = "two_factor_enabled", nullable = false)
    private Boolean twoFactorEnabled = false;

    @Column(name = "two_factor_secret")
    private String twoFactorSecret;

    /* =========================
       AUDIT
       ========================= */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /* =========================
       SPRING SECURITY
       ========================= */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
            new SimpleGrantedAuthority(role.getName().name()) // ROLE_ADMIN, ROLE_USER
        );
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return status != UserStatus.DELETED;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.LOCKED &&
               (accountLockedUntil == null ||
                accountLockedUntil.isBefore(LocalDateTime.now()));
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status == UserStatus.ACTIVE;
    }

    /* =========================
       ENUMS (UNCHANGED)
       ========================= */
    public enum Gender {
        MALE, FEMALE, OTHER
    }

    public enum UserStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        LOCKED,
        DELETED
    }
}