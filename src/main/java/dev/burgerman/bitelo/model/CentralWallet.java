package dev.burgerman.bitelo.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "central_wallet", uniqueConstraints = {
        @UniqueConstraint(name = "uk_central_wallet_address", columnNames = { "address" })
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CentralWallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "address", nullable = false, unique = true, length = 128)
    private String address;

    @Column(name = "encrypted_private_key", columnDefinition = "text", nullable = false)
    private String encryptedPrivateKey;

    @Column(name = "is_hot", nullable = false)
    @Builder.Default
    private boolean isHot = true;

    @Column(name = "threshold_to_sweep", precision = 30, scale = 18)
    private BigDecimal thresholdToSweep;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;
}
