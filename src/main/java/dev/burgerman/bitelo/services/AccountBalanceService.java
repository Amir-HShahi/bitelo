package dev.burgerman.bitelo.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.model.AccountBalance;
import dev.burgerman.bitelo.model.DepositTransaction;
import dev.burgerman.bitelo.model.LedgerEntry;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.DepositTxStatus;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.enums.LedgerType;
import dev.burgerman.bitelo.model.exception.DomainException;
import dev.burgerman.bitelo.repository.AccountBalanceRepo;
import dev.burgerman.bitelo.repository.LedgerEntryRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountBalanceService {
    private final AccountBalanceRepo accountBalanceRepo;
    private final LedgerEntryRepo ledgerRepo;
    private final DepositTransactionService depositTransactionService;

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void creditDeposit(DepositTransaction depositTransaction) {
        log.info("Updating account balance for confirmed deposit txId: {}", depositTransaction.getTxId());
        if (depositTransaction.getStatus() == DepositTxStatus.CREDITED) {
            log.warn("Deposit already credited: {}", depositTransaction.getTxId());
            return; // Prevent double-crediting
        }
        User user = depositTransaction.getDepositWallet().getUser();
        AccountBalance accountBalance = accountBalanceRepo.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new DomainException("Account balance not found for user: " + user.getId(),
                        DomainErrorType.ACCOUNT_NOT_FOUND));

        BigDecimal balanceBefore = accountBalance.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(depositTransaction.getAmount());

        accountBalance.setBalance(balanceAfter);
        accountBalanceRepo.save(accountBalance);

        LedgerEntry ledger = LedgerEntry.builder()
                .amount(depositTransaction.getAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .user(user)
                .type(LedgerType.DEPOSIT)
                .reference("DepositTransaction")
                .sourceEntityId(depositTransaction.getId())
                .metadata("Deposit from " + depositTransaction.getFromAddress())
                .build();

        ledgerRepo.save(ledger);

        depositTransactionService.markAsCredited(depositTransaction);

        log.info("Account balance updated for accountId: {}", accountBalance.getId());
    }

    public void createAccountBalance(User user) {
        AccountBalance accountBalance = new AccountBalance();
        accountBalance.setUser(user);
        accountBalance.setBalance(BigDecimal.ZERO);
        accountBalanceRepo.save(accountBalance);
    }

}
