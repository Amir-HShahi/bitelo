package dev.burgerman.bitelo.repository;

import dev.burgerman.bitelo.model.DepositTransaction;
import dev.burgerman.bitelo.model.enums.DepositTxStatus;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface DepositTransactionRepo extends JpaRepository<DepositTransaction, UUID> {

    Optional<DepositTransaction> findByTxId(String txId);

    boolean existsByTxId(String txId);

    Page<DepositTransaction> findByDepositWallet_User_IdOrderByDetectedAtDesc(UUID userId, Pageable page);

    List<DepositTransaction> findByStatus(DepositTxStatus status);

    List<DepositTransaction> findByStatusAndConfirmationsLessThan(DepositTxStatus status, int confThreshold);

    List<DepositTransaction> findByStatusIn(List<DepositTxStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DepositTransaction d where d.id = :id")
    Optional<DepositTransaction> findByIdForUpdate(@Param("id") UUID id);

    /**
     * Safely increments the retryCount for the given DepositTransaction using
     * pessimistic locking.
     * 
     * @param id the UUID of the DepositTransaction
     * @return true if incremented, false if not found
     */
    @Transactional
    default boolean incrementRetryCount(UUID id) {
        Optional<DepositTransaction> opt = findByIdForUpdate(id);
        if (opt.isPresent()) {
            DepositTransaction tx = opt.get();
            tx.setRetryCount(tx.getRetryCount() + 1);
            save(tx);
            return true;
        }
        return false;
    }
}
