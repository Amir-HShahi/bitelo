package dev.burgerman.bitelo.repository;

import dev.burgerman.bitelo.model.Transaction;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.TransactionStatus;
import dev.burgerman.bitelo.model.enums.TransactionType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepo extends JpaRepository<Transaction, UUID> {

    // Get all transactions for a specific user (as sender or receiver)
    List<Transaction> findByFromUserOrToUserOrderByCreatedAtDesc(User fromUser, User toUser);

    // Get all transactions by status
    List<Transaction> findByStatus(TransactionStatus status);

    // Optional: filter by type
    List<Transaction> findByType(TransactionType type);
}
