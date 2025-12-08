package dev.burgerman.bitelo.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import dev.burgerman.bitelo.model.LedgerEntry;

@Repository
public interface LedgerEntryRepo extends JpaRepository<LedgerEntry, UUID> {
    Page<LedgerEntry> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Optional<LedgerEntry> findByReference(String reference);

    List<LedgerEntry> findByCreatedAtBetween(Instant from, Instant to);
}