package dev.burgerman.bitelo.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import dev.burgerman.bitelo.model.LedgerEntry;
import dev.burgerman.bitelo.model.PaymentRequest;
import dev.burgerman.bitelo.model.Transaction;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.dto.UserInfoResponse;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.enums.PaymentRequestStatus;
import dev.burgerman.bitelo.model.enums.TransactionStatus;
import dev.burgerman.bitelo.model.enums.TransactionType;
import dev.burgerman.bitelo.model.exception.BadRequestException;
import dev.burgerman.bitelo.model.exception.NotFoundException;
import dev.burgerman.bitelo.model.exception.UserNotFoundException;
import dev.burgerman.bitelo.repository.PaymentRequestRepo;
import dev.burgerman.bitelo.repository.TransactionRepo;
import dev.burgerman.bitelo.repository.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {
        private static final Integer EXPIRE_DURATION_MINUTES = 5;

        private final TransactionRepo transactionRepo;
        private final PaymentRequestRepo paymentRequestRepo;
        private final UserRepo userRepo;
        private final AccountBalanceService accountBalanceService;

        @Transactional
        public LedgerEntry transfer(User user, String toHandle, BigDecimal amount) {
                User recipient = userRepo.findByHandle(toHandle)
                                .orElseThrow(() -> new UserNotFoundException("Recipient not found",
                                                DomainErrorType.USER_NOT_FOUND));
                Transaction tx = Transaction.builder()
                                .fromUser(user)
                                .toUser(recipient)
                                .amount(amount)
                                .type(TransactionType.TRANSFER)
                                .status(TransactionStatus.SUCCESS)
                                .build();

                LedgerEntry ledgerEntry = accountBalanceService.transfer(tx);
                tx = transactionRepo.save(tx);
                return ledgerEntry;
        }

        public PaymentRequest createPaymentRequest(User receiver, BigDecimal amount) {
                PaymentRequest request = PaymentRequest.builder()
                                .receiver(receiver)
                                .amount(amount)
                                .status(PaymentRequestStatus.PENDING)
                                .expiresAt(Instant.now().plusSeconds(EXPIRE_DURATION_MINUTES * 60))
                                .build();

                return paymentRequestRepo.save(request);
        }

        @Transactional
        public LedgerEntry payPaymentRequest(User payer, UUID paymentRequestId) {
                PaymentRequest paymentRequest = paymentRequestRepo.findById(paymentRequestId)
                                .orElseThrow(() -> new NotFoundException("Payment request not found",
                                                DomainErrorType.PAYMENT_REQUEST_NOT_FOUND));

                if (!PaymentRequestStatus.PENDING.equals(paymentRequest.getStatus())) {
                        throw new BadRequestException("Payment request is not in PENDING status",
                                        DomainErrorType.PAYMENT_REQUEST_NOT_FOUND);
                }

                if (paymentRequest.getExpiresAt().isBefore(Instant.now())) {
                        paymentRequest.setStatus(PaymentRequestStatus.EXPIRED);
                        paymentRequestRepo.save(paymentRequest);
                        throw new BadRequestException("Payment request has expired",
                                        DomainErrorType.PAYMENT_REQUEST_EXPIRED);
                }

                if (payer.getId().equals(paymentRequest.getReceiver().getId())) {
                        throw new BadRequestException("Cannot pay your own payment request",
                                        DomainErrorType.BAD_REQUEST);
                }

                Transaction tx = Transaction.builder()
                                .fromUser(payer)
                                .toUser(paymentRequest.getReceiver())
                                .amount(paymentRequest.getAmount())
                                .type(TransactionType.PAY)
                                .status(TransactionStatus.SUCCESS)
                                .build();

                LedgerEntry ledgerEntry = accountBalanceService.transfer(tx);
                transactionRepo.save(tx);

                paymentRequest.setStatus(PaymentRequestStatus.PAID);
                paymentRequest.setPaidAt(Instant.now());
                paymentRequestRepo.save(paymentRequest);
                return ledgerEntry;
        }

        public PaymentRequest getPaymentRequest(User user, UUID id) {
                PaymentRequest paymentRequest = paymentRequestRepo.findById(id)
                                .orElseThrow(() -> new NotFoundException("Payment request not found",
                                                DomainErrorType.PAYMENT_REQUEST_NOT_FOUND));

                if (!paymentRequest.getReceiver().getId().equals(user.getId())) {
                        throw new NotFoundException("Payment request not found",
                                        DomainErrorType.PAYMENT_REQUEST_NOT_FOUND);
                }

                return paymentRequest;
        }

        public UserInfoResponse getUserInfoByUsername(String username) {
                User user = userRepo.findByHandle(username)
                                .orElseThrow(() -> new UserNotFoundException("User not found",
                                                DomainErrorType.USER_NOT_FOUND));
                return UserInfoResponse.builder()
                                .firstName(user.getFirstName())
                                .lastName(user.getLastName())
                                .profilePictureUrl(user.getProfilePictureUrl())
                                .profileThumbnailUrl(user.getProfileThumbnailUrl())
                                .build();
        }

        public UserInfoResponse getUserInfoByPaymentId(UUID paymentId) {
                PaymentRequest paymentRequest = paymentRequestRepo.findById(paymentId)
                                .orElseThrow(() -> new NotFoundException("Payment request not found",
                                                DomainErrorType.PAYMENT_REQUEST_NOT_FOUND));
                User user = paymentRequest.getReceiver();
                return UserInfoResponse.builder()
                                .firstName(user.getFirstName())
                                .lastName(user.getLastName())
                                .profilePictureUrl(user.getProfilePictureUrl())
                                .profileThumbnailUrl(user.getProfileThumbnailUrl())
                                .build();
        }
}
