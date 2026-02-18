package dev.burgerman.bitelo.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.model.SweepRecord;
import dev.burgerman.bitelo.model.enums.SweepStatus;

@Repository
public interface SweepRecordRepo extends JpaRepository<SweepRecord, UUID> {
    Page<SweepRecord> findByStatus(SweepStatus status, Pageable pageable);

    Optional<SweepRecord> findByBatchId(String batchId);

    Optional<SweepRecord> findByTxId(String txId);

    @Modifying
    @Transactional
    @Query("update SweepRecord s set s.status = :status, s.txId = :txId where s.id = :id")
    int markBroadcasted(@Param("id") UUID id, @Param("txId") String txId, @Param("status") SweepStatus status);
}
