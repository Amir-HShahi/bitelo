package dev.burgerman.bitelo.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.model.AccountBalance;
import dev.burgerman.bitelo.model.DepositTransaction;
import dev.burgerman.bitelo.model.LedgerEntry;
import dev.burgerman.bitelo.model.Transaction;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.dto.WithdrawRequest;
import dev.burgerman.bitelo.model.enums.DepositTxStatus;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.BadRequestException;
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

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void debitWithdraw(
            User user,
            BigDecimal amount,
            String destinationAddress) {
        log.info("Debiting account for withdrawal. user: {}, amount: {}, dest: {}", user.getId(), amount,
                destinationAddress);

        AccountBalance accountBalance = accountBalanceRepo.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new DomainException("Account balance not found for user: " + user.getId(),
                        DomainErrorType.ACCOUNT_NOT_FOUND));

        BigDecimal balanceBefore = accountBalance.getBalance();
        BigDecimal networkFee = BigDecimal.valueOf(0);
        BigDecimal totalDebit = amount.add(networkFee);

        if (balanceBefore.compareTo(totalDebit) < 0) {
            throw new BadRequestException("Insufficient funds for withdrawal", DomainErrorType.INSUFFICIENT_FUNDS);
        }

        BigDecimal balanceAfter = balanceBefore.subtract(totalDebit);

        // Mock withdrawal transaction id (replace with real withdraw tx creation when
        // available)
        String txId = java.util.UUID.randomUUID().toString();

        // Record ledger (service will store negative amount for debit)
        ledgerEntryService.recordWithdrawalTransaction(user, amount, destinationAddress, txId, balanceBefore,
                balanceAfter);

        // Update and persist account balance
        accountBalance.setBalance(balanceAfter);
        accountBalanceRepo.save(accountBalance);

        // Mock sending to wallet / withdrawal processing (replace with real call when
        // available)
        log.info("Withdrawal processed (mock). user={}, txId={}, amount={}, fee={}, balanceBefore={}, balanceAfter={}",
                user.getId(), txId, amount, networkFee, balanceBefore, balanceAfter);

    }

    public void createAccountBalance(User user) {
        AccountBalance accountBalance = new AccountBalance();
        accountBalance.setUser(user);
        accountBalance.setBalance(BigDecimal.ZERO);
        accountBalanceRepo.save(accountBalance);
    }

    public void validateSufficientFunds(User user, WithdrawRequest request) {
        AccountBalance accountBalance = user.getBalance();
        BigDecimal balance = accountBalance.getBalance();
        BigDecimal amount = request.amount();
        BigDecimal networkFee = BigDecimal.valueOf(0);
        BigDecimal totalDeduction = amount.add(networkFee);
        if (balance.compareTo(totalDeduction) < 0) {
            throw new BadRequestException("Insufficient funds for withdrawal", DomainErrorType.INSUFFICIENT_FUNDS);
        }
    }

    public void ensureSufficientBalance(User user, BigDecimal amount) {
        AccountBalance accountBalance = user.getBalance();
        BigDecimal balance = accountBalance.getBalance();
        if (balance.compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds", DomainErrorType.INSUFFICIENT_FUNDS);
        }
    }

    public LedgerEntry transfer(Transaction tx) {
        ensureSufficientBalance(tx.getFromUser(), tx.getAmount());
        AccountBalance fromBalance = tx.getFromUser().getBalance();
        BigDecimal fromBeforeBalance = fromBalance.getBalance();
        AccountBalance toBalance = tx.getToUser().getBalance();
        BigDecimal toBeforeBalance = toBalance.getBalance();
        fromBalance.setBalance(fromBalance.getBalance().subtract(tx.getAmount()));
        toBalance.setBalance(toBalance.getBalance().add(tx.getAmount()));
        fromBalance = accountBalanceRepo.save(fromBalance);
        toBalance = accountBalanceRepo.save(toBalance);
        LedgerEntry ledgerEntry = ledgerEntryService.recordTransfer(
                tx,
                fromBeforeBalance,
                fromBalance,
                toBeforeBalance,
                toBalance);
        return ledgerEntry;
    }
}
