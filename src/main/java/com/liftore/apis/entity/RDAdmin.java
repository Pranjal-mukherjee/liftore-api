package com.liftore.apis.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "rdes_admin")
@SQLRestriction("visibility = true")
@NamedQuery(
        name = "RDAdmin.get",
        query = "SELECT u FROM RDUser u where u.visibility=true"
)
public class RDAdmin implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    @Column(unique = true)
    private String email;
    private String mobileNumber;
    private String password;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean isNumberVerified = true;
    @Column(updatable = false)
    private Instant createdAt;

    private Instant updatedAt;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean visibility = true;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isVisibility() {
        return visibility;
    }

    public void setVisibility(boolean visibility) {
        this.visibility = visibility;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return visibility;
    }

    @Override
    public boolean isAccountNonLocked() {
        return visibility;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return visibility;
    }

    @Override
    public boolean isEnabled() {
        return visibility;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    public String getRolesString() {
        return getAuthorities().stream()
                .map(GrantedAuthority::getAuthority) // Extract the role (like "ADMIN", "USER")
                .collect(Collectors.joining(","));    // Join them with commas
    }
}