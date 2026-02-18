package dev.burgerman.bitelo.model;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(length = 30, nullable = false, unique = true)
    private String handle;

    @Column(length = 20, nullable = false, unique = true)
    private String phoneNumber;

    @Column(length = 50)
    private String firstName = "John";

    @Column(length = 50)
    private String lastName = "Doe";

    @Column(name = "profile_picture_url", length = 500)
    private String profilePictureUrl;

    @Column(name = "profile_thumbnail_url", length = 500)
    private String profileThumbnailUrl;

    @Column(name = "profile_picture_uploaded_at")
    private LocalDateTime profilePictureUploadedAt;

    @Column(nullable = false)
    private boolean verified = false;

    @Column(nullable = false)
    private boolean twoFAVerified = false;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String google2FASecretCode;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Otp> userOtps;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private DepositWallet depositWallet;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private AccountBalance balance;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority("USER"));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return this.id.toString();
    }
}
