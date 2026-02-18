package dev.burgerman.bitelo.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dev.burgerman.bitelo.model.CentralWallet;

@Repository
public interface CentralWalletRepo extends JpaRepository<CentralWallet, UUID> {
    Optional<CentralWallet> findByAddress(String address);

    List<CentralWallet> findByIsHotTrue();
}
