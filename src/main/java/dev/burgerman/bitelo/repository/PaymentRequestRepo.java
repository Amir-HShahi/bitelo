package dev.burgerman.bitelo.repository;

import dev.burgerman.bitelo.model.PaymentRequest;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.PaymentRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentRequestRepo extends JpaRepository<PaymentRequest, UUID> {

    // Find all active requests for a user
    List<PaymentRequest> findByReceiverAndStatus(User receiver, PaymentRequestStatus status);

    // Find by status only
    List<PaymentRequest> findByStatus(PaymentRequestStatus status);

    // Optional: find expired requests
    List<PaymentRequest> findByStatusAndExpiresAtBefore(PaymentRequestStatus status, java.time.Instant now);
}
