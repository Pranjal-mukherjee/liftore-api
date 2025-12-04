package com.liftore.apis.dashboard.publisheruser.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.entity.RDPartner;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "rdes_partner_user")
public class RDPartnerUser extends RDBaseEntity implements UserDetails  {
    private String firstName;
    private String lastName;
    @Column(unique = true)
    private String email;
    private String password;
    @ManyToOne
    @JoinColumn(name = "partner_id")
    private RDPartner partner;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_PARTNER_USER"));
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

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
    public String getRolesString() {
        return getAuthorities().stream()
                .map(GrantedAuthority::getAuthority) // Extract the role (like "ADMIN", "USER")
                .collect(Collectors.joining(","));    // Join them with commas
    }

    public RDPartner getPartner() {
        return partner;
    }

    public void setPartner(RDPartner partner) {
        this.partner = partner;
    }
}
