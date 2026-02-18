package dev.burgerman.bitelo.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import dev.burgerman.bitelo.model.enums.SweepStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sweep_record", indexes = {
        @Index(name = "idx_sweep_batch", columnList = "batch_id"),
        @Index(name = "idx_sweep_status", columnList = "status")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SweepRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "batch_id", length = 128)
    private String batchId;

    @Column(name = "from_address", length = 128, nullable = false)
    private String fromAddress;

    @Column(name = "to_address", length = 128, nullable = false)
    private String toAddress;

    @Column(name = "amount", precision = 30, scale = 18, nullable = false)
    private BigDecimal amount;

    @Column(name = "fee", precision = 30, scale = 18)
    private BigDecimal fee;

    @Column(name = "tx_id", length = 128, unique = true)
    private String txId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private SweepStatus status = SweepStatus.PENDING;

    @Column(name = "attempted_at")
    private Instant attemptedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "error_reason", length = 1024)
    private String errorReason;

    @Column(name = "raw_payload", columnDefinition = "text")
    private String rawPayload;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;
}
