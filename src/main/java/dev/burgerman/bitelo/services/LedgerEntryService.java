package dev.burgerman.bitelo.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.model.AccountBalance;
import dev.burgerman.bitelo.model.DepositTransaction;
import dev.burgerman.bitelo.model.LedgerEntry;
import dev.burgerman.bitelo.model.Transaction;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.enums.LedgerType;
import dev.burgerman.bitelo.model.enums.TransactionType;
import dev.burgerman.bitelo.model.exception.NotFoundException;
import dev.burgerman.bitelo.repository.LedgerEntryRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class LedgerEntryService {
    private final LedgerEntryRepo ledgerEntryRepo;

    @Transactional
    public void recordDepositTransaction(
            DepositTransaction depositTransaction,
            User user,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter) {
        log.info("Creating ledger entry for deposit transaction: {}", depositTransaction.getTxId());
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

        ledgerEntryRepo.save(ledger);
    }

    @Transactional
    public void recordWithdrawalTransaction(
            User user,
            BigDecimal amount,
            String destinationAddress,
            String txId,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter) {
        log.info("Creating ledger entry for withdrawal transaction: {}", txId);

        LedgerEntry ledger = LedgerEntry.builder()
                .amount(amount.negate()) // Negative for debit
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .user(user)
                .type(LedgerType.WITHDRAWAL)
                .reference("WithdrawalTransaction")
                .sourceEntityId(null) // Or withdrawalTransaction.getId()
                .metadata("Withdrawal to " + destinationAddress + ", txId: " + txId)
                .build();

        ledgerEntryRepo.save(ledger);
    }

    public List<LedgerEntry> getLedgerEntriesByUserAndType(User user, LedgerType type) {
        log.info("Fetching ledger entries for user: {} and type: {}", user.getId(), type);
        return ledgerEntryRepo.findByUserAndTypeOrderByCreatedAtDesc(user, type);
    }

    public List<LedgerEntry> getLedgerEntriesByUser(User user) {
        log.info("Fetching all ledger entries for user: {}", user.getId());
        return ledgerEntryRepo.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public LedgerEntry getDepositLedgerById(UUID id) {
        log.info("Fetching deposit ledger entry by id: {}", id);
        return ledgerEntryRepo.findById(id)
                .filter(entry -> LedgerType.DEPOSIT.equals(entry.getType()))
                .orElseThrow(() -> new NotFoundException("Deposit ledger not found for id: " + id,
                        DomainErrorType.LEDGER_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public LedgerEntry getWithdrawLedgerById(UUID id) {
        log.info("Fetching withdraw ledger entry by id: {}", id);
        return ledgerEntryRepo.findById(id)
                .filter(entry -> LedgerType.WITHDRAWAL.equals(entry.getType()))
                .orElseThrow(() -> new NotFoundException("Withdraw ledger not found for id: " + id,
                        DomainErrorType.LEDGER_NOT_FOUND));
    }

    public LedgerEntry recordTransfer(Transaction tx, BigDecimal fromBeforeBalance, AccountBalance fromBalance,
            BigDecimal toBeforeBalance, AccountBalance toBalance) {
        log.info("Creating ledger entries for transfer transaction: {}", tx.getId());

        LedgerEntry fromLedger = LedgerEntry.builder()
                .amount(tx.getAmount().negate())
                .balanceBefore(fromBeforeBalance)
                .balanceAfter(fromBalance.getBalance())
                .user(fromBalance.getUser())
                .type(tx.getType() == TransactionType.TRANSFER ? LedgerType.TRANSFER : LedgerType.PAY)
                .reference("TransferTransaction")
                .sourceEntityId(tx.getId())
                .metadata("Transfer to user " + toBalance.getUser().getId() + ", amount: " + tx.getAmount())
                .build();

        fromLedger = ledgerEntryRepo.save(fromLedger);

        LedgerEntry toLedger = LedgerEntry.builder()
                .amount(tx.getAmount())
                .balanceBefore(toBeforeBalance)
                .balanceAfter(toBalance.getBalance())
                .user(toBalance.getUser())
                .type(tx.getType() == TransactionType.TRANSFER ? LedgerType.TRANSFER : LedgerType.PAY)
                .reference("TransferTransaction")
                .sourceEntityId(tx.getId())
                .metadata("Transfer from user " + fromBalance.getUser().getId() + ", amount: " + tx.getAmount())
                .build();

        ledgerEntryRepo.save(toLedger);

        log.info("Successfully created ledger entries for transfer from user {} to user {}",
                fromBalance.getUser().getId(), toBalance.getUser().getId());

        return fromLedger;
    }
}
