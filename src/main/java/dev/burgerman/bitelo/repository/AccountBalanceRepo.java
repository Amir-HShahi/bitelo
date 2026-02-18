package dev.burgerman.bitelo.repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dev.burgerman.bitelo.model.AccountBalance;
import jakarta.persistence.LockModeType;

@Repository
public interface AccountBalanceRepo extends JpaRepository<AccountBalance, UUID> {
    Optional<AccountBalance> findByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from AccountBalance b where b.user.id = :userId")
    Optional<AccountBalance> findByUserIdForUpdate(@Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("update AccountBalance b set b.balance = b.balance + :delta where b.user.id = :userId")
    int incrementBalance(@Param("userId") UUID userId, @Param("delta") BigDecimal delta);
}
