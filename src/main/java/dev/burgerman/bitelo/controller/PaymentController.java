package dev.burgerman.bitelo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import dev.burgerman.bitelo.mapper.LedgerMapper;
import dev.burgerman.bitelo.mapper.PaymentRequestMapper;
import dev.burgerman.bitelo.model.LedgerEntry;
import dev.burgerman.bitelo.model.PaymentRequest;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.annotation.swagger.ApiBearerAuth;
import dev.burgerman.bitelo.model.annotation.swagger.ApiInternalServerErrorResponse;
import dev.burgerman.bitelo.model.dto.LedgerResponse;
import dev.burgerman.bitelo.model.dto.PayPaymentRequest;
import dev.burgerman.bitelo.model.dto.PaymentCreateRequest;
import dev.burgerman.bitelo.model.dto.PaymentRequestResponse;
import dev.burgerman.bitelo.model.dto.TransferRequest;
import dev.burgerman.bitelo.services.PaymentService;
import dev.burgerman.bitelo.model.dto.UserInfoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
@ApiInternalServerErrorResponse
@ApiBearerAuth
@Tag(name = "Payment Management", description = "Endpoints to manage payments")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Transfer funds to another user", description = "Transfers specified amount from authenticated user to another user by username.")
    @ApiResponse(responseCode = "202", description = "Transfer processed")
    public LedgerResponse transfer(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody TransferRequest request) {
        LedgerEntry ledgerEntry = paymentService.transfer(user, request.recipientUsername(), request.amount());
        return LedgerMapper.toLedgerResponse(ledgerEntry);
    }

    @PostMapping("/payment-request")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a payment request", description = "Creates a payment request for receiving funds via QR/NFC.")
    @ApiResponse(responseCode = "201", description = "Payment request created")
    public PaymentRequestResponse createPaymentRequest(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PaymentCreateRequest request) {
        PaymentRequest paymentRequest = paymentService.createPaymentRequest(user, request.amount());
        return PaymentRequestMapper.toPaymentRequestResponse(paymentRequest);
    }

    @GetMapping("/payment-request/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Retrieve a payment request", description = "Retrieves a payment request by ID.")
    @ApiResponse(responseCode = "202", description = "Payment request retrieved")
    public PaymentRequestResponse retrievePaymentRequest(
            @AuthenticationPrincipal User user,
            @PathVariable UUID id) {
        PaymentRequest paymentRequest = paymentService.getPaymentRequest(user, id);
        return PaymentRequestMapper.toPaymentRequestResponse(paymentRequest);
    }

    @PostMapping("/pay")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Pay a payment request", description = "Pays an existing payment request using QR/NFC token.")
    @ApiResponse(responseCode = "202", description = "Payment processed")
    public LedgerResponse payPaymentRequest(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PayPaymentRequest request) {
        LedgerEntry ledgerEntry = paymentService.payPaymentRequest(user, request.paymentRequestId());
        return LedgerMapper.toLedgerResponse(ledgerEntry);
    }

    @GetMapping("/user-info/username/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get user info by username", description = "Retrieves user information by username.")
    @ApiResponse(responseCode = "200", description = "User info retrieved")
    public UserInfoResponse getUserInfoByUsername(
            @AuthenticationPrincipal User user,
            @PathVariable String username) {
        return paymentService.getUserInfoByUsername(username);
    }

    @GetMapping("/user-info/payment/{paymentId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get user info by payment id", description = "Retrieves user information by payment request id.")
    @ApiResponse(responseCode = "200", description = "User info retrieved")
    public UserInfoResponse getUserInfoByPaymentId(
            @AuthenticationPrincipal User user,
            @PathVariable UUID paymentId) {
        return paymentService.getUserInfoByPaymentId(paymentId);
    }
}
