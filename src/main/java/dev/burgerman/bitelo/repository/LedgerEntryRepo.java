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
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.LedgerType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface LedgerEntryRepo extends JpaRepository<LedgerEntry, UUID> {
    Page<LedgerEntry> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Optional<LedgerEntry> findByReference(String reference);

    List<LedgerEntry> findByCreatedAtBetween(Instant from, Instant to);

    @Query("SELECT l FROM LedgerEntry l WHERE l.user = :user AND l.type = :type ORDER BY l.createdAt DESC")
    List<LedgerEntry> findByUserAndTypeOrderByCreatedAtDesc(@Param("user") User user, @Param("type") LedgerType type);

    @Query("SELECT l FROM LedgerEntry l WHERE l.user = :user ORDER BY l.createdAt DESC")
    List<LedgerEntry> findByUserOrderByCreatedAtDesc(@Param("user") User user);
}
