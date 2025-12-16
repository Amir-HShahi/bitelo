package dev.burgerman.bitelo.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Table;
import jakarta.persistence.Index;

import dev.burgerman.bitelo.model.enums.DepositTxStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "deposit_transaction", indexes = {
        @Index(name = "idx_deposit_tx_status", columnList = "status"),
        @Index(name = "idx_deposit_tx_address", columnList = "deposit_wallet_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Builder
public class DepositTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "deposit_wallet_id", nullable = false)
    private DepositWallet depositWallet;

    @Column(nullable = false, unique = true, length = 128)
    private String txId;

    @Column(length = 128)
    private String fromAddress;

    @Column(length = 128, nullable = false)
    private String toAddress;

    @Column(nullable = false, precision = 30, scale = 18)
    private BigDecimal amount;

    @Column(precision = 30, scale = 18)
    private BigDecimal fee;

    @Column
    private Long blockNumber;

    @Column(nullable = false)
    private Integer confirmations;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    @Builder.Default
    private DepositTxStatus status = DepositTxStatus.DETECTED;

    @Column(nullable = false)
    private Instant detectedAt;

    @Column
    private Instant lastSeenAt;

    @Column
    private Instant creditedAt;

    @Column(columnDefinition = "text")
    private String rawPayload;

    @Column(nullable = false)
    @Builder.Default
    private int retryCount = 0;

    @Column(length = 1024)
    private String errorReason;

    @Version
    private Long version;
}