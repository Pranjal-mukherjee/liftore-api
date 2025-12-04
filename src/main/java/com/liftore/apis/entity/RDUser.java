package com.liftore.apis.entity;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.payment.order.RDOrder;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "rdes_user")
@SQLRestriction("visibility = true")
public class RDUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String password;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean isNumberVerified = false;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RDGender gender = RDGender.UNISEX;
    @Column(updatable = false)
    private Instant createdAt;

    private Instant updatedAt;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean visibility = true;
    private String partner;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "user", fetch = FetchType.LAZY)
    private List<RDOTP> otps;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "rdes_user_token_mapping",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "token_id")
    )
    private Set<RDToken> tokens;
    @OneToMany(mappedBy = "user")
    private List<RDUserAddress> addresses;

    @OneToMany(fetch = FetchType.LAZY)
    private List<RDUserCart> userCarts;

    @OneToMany(mappedBy = "user")
    private List<RDOrder> orders;

    @Column
    private Integer ssoUserId;

    public String formatFullName() {
        StringBuilder fullName = new StringBuilder();

        if (CommonUtils.isValidString(this.getFirstName())) {
            fullName.append(this.getFirstName());
        }
        if (CommonUtils.isValidString(this.getLastName())) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(this.getLastName());
        }

        return fullName.toString().trim();
    }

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
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return mobileNumber;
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

    public List<RDOTP> getOtps() {
        return otps;
    }

    public void setOtps(List<RDOTP> otps) {
        this.otps = otps;
    }

    public boolean isNumberVerified() {
        return isNumberVerified;
    }

    public void setNumberVerified(boolean numberVerified) {
        isNumberVerified = numberVerified;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
    }

    public Set<RDToken> getTokens() {
        return tokens;
    }

    public void setTokens(Set<RDToken> tokens) {
        this.tokens = tokens;
    }

    public List<RDUserAddress> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<RDUserAddress> addresses) {
        this.addresses = addresses;
    }

    public List<RDUserCart> getUserCarts() {
        return userCarts;
    }

    public void setUserCarts(List<RDUserCart> userCarts) {
        this.userCarts = userCarts;
    }

    public List<RDOrder> getOrders() {
        return orders;
    }

    public void setOrders(List<RDOrder> orders) {
        this.orders = orders;
    }

    public void addOTP(RDOTP otp) {
        if (this.otps == null) {
            this.otps = new ArrayList<>();
        }
        otps.add(otp);
    }

    public Integer getSsoUserId() {
        return ssoUserId;
    }

    public void setSsoUserId(Integer ssoUserId) {
        this.ssoUserId = ssoUserId;
    }

    public String getRolesString() {
        return getAuthorities().stream()
                .map(GrantedAuthority::getAuthority) // Extract the role (like "ADMIN", "USER")
                .collect(Collectors.joining(","));    // Join them with commas
    }
}