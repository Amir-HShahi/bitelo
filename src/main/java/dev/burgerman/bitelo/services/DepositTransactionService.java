package dev.burgerman.bitelo.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.listener.events.DepositConfirmationEvent;
import dev.burgerman.bitelo.model.DepositTransaction;
import dev.burgerman.bitelo.model.DepositWallet;
import dev.burgerman.bitelo.model.enums.DepositTxStatus;
import dev.burgerman.bitelo.repository.DepositTransactionRepo;
import dev.burgerman.bitelo.tron.client.TronGridService;
import dev.burgerman.bitelo.tron.dto.response.AccountTransactionsResponse;
import dev.burgerman.bitelo.tron.dto.response.TransactionInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class DepositTransactionService {
    private final DepositTransactionRepo depositTransactionRepo;
    private final TronGridService tronService;
    private final ApplicationEventPublisher eventPublisher;

    public void processIncomingTransaction(DepositWallet wallet, AccountTransactionsResponse.TransactionData tx) {
        if (depositTransactionRepo.existsByTxId(tx.getTxID())) {
            return;
        }

        // Extract amount from raw_data
        Long amountSun = tx.getRaw_data().getContract().get(0)
                .getParameter().getValue().getAmount();
        BigDecimal amountTrx = new BigDecimal(amountSun).divide(new BigDecimal(1_000_000));
        DepositTransaction depositTx = DepositTransaction.builder()
                .depositWallet(wallet)
                .txId(tx.getTxID())
                .fromAddress(tx.getRaw_data().getContract().get(0)
                        .getParameter().getValue().getOwner_address())
                .toAddress(wallet.getBlockchainAddress())
                .amount(amountTrx)
                .blockNumber(tx.getBlockNumber().longValue())
                .status(DepositTxStatus.DETECTED)
                .detectedAt(Instant.now())
                .confirmations(0)
                .build();

        depositTransactionRepo.save(depositTx);
        log.info("New deposit detected: {} TRX to wallet {}", amountTrx, wallet.getId());
    }

    @Scheduled(fixedDelay = 15000) // every 15 seconds
    @Transactional
    public void monitorConfirmations() {
        log.info("Monitoring deposit transaction confirmations");
        List<DepositTransaction> detectedTransactions = depositTransactionRepo
            .findByStatusIn(List.of(DepositTxStatus.DETECTED, DepositTxStatus.CONFIRMED));

        if (detectedTransactions.isEmpty()) {
            return;
        }

        Long currentBlockNumber = null;
        try {
            currentBlockNumber = tronService.getCurrentBlockNumber();
        } catch (Exception e) {
            log.error("Failed to get current block number", e);
            return;
        }

        for (DepositTransaction depositTransaction : detectedTransactions) {
            try {
                TransactionInfoResponse transactionInfo = tronService.getTransactionInfo(depositTransaction.getTxId());

                // Check if transaction is in a block yet
                if (transactionInfo.getBlockNumber() == null) {
                    log.warn("Transaction not yet in block: {}", depositTransaction.getTxId());
                    continue;
                }

                // Check if transaction failed on-chain
                if ("FAILED".equals(transactionInfo.getResult())) {
                    depositTransaction.setStatus(DepositTxStatus.FAILED);
                    depositTransaction.setErrorReason("Transaction failed on blockchain");
                    depositTransactionRepo.save(depositTransaction);
                    log.error("Transaction failed on chain: {}", depositTransaction.getTxId());
                    continue;
                }

                // Calculate confirmations
                int confirmations = (int) (currentBlockNumber - transactionInfo.getBlockNumber());
                depositTransaction.setConfirmations(confirmations);
                depositTransaction.setLastSeenAt(Instant.now());

                if (confirmations >= 19) {
                    depositTransaction.setStatus(DepositTxStatus.CONFIRMED);
                    log.info("Transaction confirmed: {} with {} confirmations",
                            depositTransaction.getTxId(), confirmations);
                    eventPublisher.publishEvent(new DepositConfirmationEvent(depositTransaction));
                }

                depositTransactionRepo.save(depositTransaction);

            } catch (Exception e) {
                log.error("Error checking confirmation for tx: {}", depositTransaction.getTxId(), e);

                // Increment retry count and mark as failed after too many retries
                depositTransaction.setRetryCount(depositTransaction.getRetryCount() + 1);
                if (depositTransaction.getRetryCount() >= 10) {
                    depositTransaction.setStatus(DepositTxStatus.FAILED);
                    depositTransaction.setErrorReason("Max retry attempts exceeded: " + e.getMessage());
                }
                depositTransactionRepo.save(depositTransaction);
            }
        }
    }

    @Transactional
    public void markAsCredited(DepositTransaction depositTransaction) {
        depositTransaction.setStatus(DepositTxStatus.CREDITED);
        depositTransaction.setCreditedAt(Instant.now());
        depositTransactionRepo.save(depositTransaction);
    }
}
