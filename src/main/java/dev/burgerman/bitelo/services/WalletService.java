package dev.burgerman.bitelo.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.model.DepositWallet;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.DomainException;
import dev.burgerman.bitelo.repository.DepositWalletRepo;
import dev.burgerman.bitelo.tron.client.TronGridService;
import dev.burgerman.bitelo.tron.dto.request.GetAccountTransactionsRequest;
import dev.burgerman.bitelo.tron.dto.response.AccountTransactionsResponse;
import dev.burgerman.bitelo.util.AesEncryptionUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.tron.trident.core.key.KeyPair;
import org.tron.trident.utils.Numeric;

@Service
@Slf4j
@RequiredArgsConstructor
public class WalletService {
    @Value("${KEY_ENCRYPTION_PASSWORD}")
    private String encryptionPassword;

    private final DepositWalletRepo depositWalletRepo;
    private final DepositTransactionService depositTransactionService;
    private final TronGridService tronService;

    @Transactional
    public void createDepositWallet(User user) {
        KeyPair keyPair = KeyPair.generate();
        String privateKeyHex = Numeric.toHexStringNoPrefix(keyPair.toPrivateKey().getBytes());
        String address = keyPair.toBase58CheckAddress();

        DepositWallet depositWallet = DepositWallet.builder()
                .blockchainAddress(address)
                .encryptedPrivateKey(encryptPrivateKey(privateKeyHex))
                .lastBalance(BigDecimal.ZERO)
                .user(user)
                .build();

        depositWallet = depositWalletRepo.save(depositWallet);
        user.setDepositWallet(depositWallet);
    }

    private String encryptPrivateKey(String privateKey) {
        try {
            return AesEncryptionUtil.encrypt(privateKey, encryptionPassword);
        } catch (Exception e) {
            log.error("Failed to encrypt private key", e);
            throw new DomainException("Failed to encrypt private key", DomainErrorType.ENCRYPTION_FAILED);
        }
    }

    @Scheduled(fixedRate = 10000)
    public void monitorDeposits() {
        log.info("Monitoring incoming deposits");
        List<DepositWallet> wallets = depositWalletRepo.findAll();

        for (DepositWallet depositWallet : wallets) {
            try {
                String address = depositWallet.getBlockchainAddress();
                // Long lastCheckTime = depositWallet.getLastCheckedAt() != null
                //         ? depositWallet.getLastCheckedAt().toEpochMilli()
                //         : System.currentTimeMillis() - 60000; // last minute if null

                GetAccountTransactionsRequest request = GetAccountTransactionsRequest.builder()
                        .address(address)
                        .onlyConfirmed(true)
                        .onlyTo(true)
                        // .minTimestamp(lastCheckTime)
                        .build();

                AccountTransactionsResponse response = tronService.getAccountTransactions(request);

                if (response.getSuccess() && response.getData() != null) {
                    for (AccountTransactionsResponse.TransactionData tx : response.getData()) {
                        depositTransactionService.processIncomingTransaction(depositWallet, tx);
                    }

                    depositWallet.setLastCheckedAt(Instant.now());
                    depositWalletRepo.save(depositWallet);
                }

            } catch (Exception e) {
                log.error("Error monitoring deposits for wallet: {}", depositWallet.getId(), e);
            }
        }
    }
}
