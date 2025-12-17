package dev.burgerman.bitelo.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.model.AccountBalance;
import dev.burgerman.bitelo.model.DepositTransaction;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.DepositTxStatus;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.DomainException;
import dev.burgerman.bitelo.repository.AccountBalanceRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountBalanceService {
    private final AccountBalanceRepo accountBalanceRepo;
    private final LedgerEntryService ledgerEntryService;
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
        ledgerEntryService.recordDepositTransaction(depositTransaction, user, balanceBefore, balanceAfter);

        accountBalance.setBalance(balanceAfter);
        accountBalanceRepo.save(accountBalance);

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
