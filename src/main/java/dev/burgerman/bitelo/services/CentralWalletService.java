package dev.burgerman.bitelo.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.tron.trident.core.key.KeyPair;
import org.tron.trident.utils.Numeric;

import dev.burgerman.bitelo.model.CentralWallet;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.DomainException;
import dev.burgerman.bitelo.repository.CentralWalletRepo;
import dev.burgerman.bitelo.util.AesEncryptionUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CentralWalletService {
    @Value("${KEY_ENCRYPTION_PASSWORD}")
    private String encryptionPassword;

    private final CentralWalletRepo centralWalletRepo;

    public CentralWallet getCentralWallet() {
        List<CentralWallet> wallets = centralWalletRepo.findAll();
        if (wallets.isEmpty()) {
            throw new DomainException("Central wallet not initialized", DomainErrorType.WALLET_NOT_FOUND);
        }
        return wallets.get(0);
    }

    public void initializeCentralWallet() {
        List<CentralWallet> wallets = centralWalletRepo.findAll();
        if (!wallets.isEmpty()) {
            return;
        }

        KeyPair keyPair = KeyPair.generate();
        String privateKeyHex = Numeric.toHexStringNoPrefix(keyPair.toPrivateKey().getBytes());
        String address = keyPair.toBase58CheckAddress();

        CentralWallet centralWallet = CentralWallet.builder()
                .address(address)
                .encryptedPrivateKey(encryptPrivateKey(privateKeyHex))
                .build();

        centralWalletRepo.save(centralWallet);
        log.info("Central wallet initialized with address: {}", address);
    }

    private String encryptPrivateKey(String privateKey) {
        try {
            return AesEncryptionUtil.encrypt(privateKey, encryptionPassword);
        } catch (Exception e) {
            log.error("Failed to encrypt private key", e);
            throw new DomainException("Failed to encrypt private key", DomainErrorType.ENCRYPTION_FAILED);
        }
    }
}
