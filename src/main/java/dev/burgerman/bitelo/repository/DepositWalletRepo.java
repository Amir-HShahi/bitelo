package dev.burgerman.bitelo.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dev.burgerman.bitelo.model.DepositWallet;
import dev.burgerman.bitelo.model.enums.DepositWalletStatus;

@Repository
public interface DepositWalletRepo extends JpaRepository<DepositWallet, UUID> {
    Optional<DepositWallet> findByBlockchainAddress(String blockchainAddress);

    List<DepositWallet> findByUser_Id(UUID userId);

    List<DepositWallet> findByStatus(DepositWalletStatus status);

    @Query("select d from DepositWallet d where d.lastBalance >= :threshold and d.status = :status")
    List<DepositWallet> findAddressesForSweep(
            @Param("threshold") BigDecimal threshold,
            @Param("status") DepositWalletStatus status);
}
