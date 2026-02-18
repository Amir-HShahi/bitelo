package dev.burgerman.bitelo.mapper;

import dev.burgerman.bitelo.model.PaymentRequest;
import dev.burgerman.bitelo.model.dto.PaymentRequestResponse;

public abstract class PaymentRequestMapper {
    public static PaymentRequestResponse toPaymentRequestResponse(PaymentRequest pr) {
        if (pr == null)
            return null;

        return PaymentRequestResponse.builder()
                .id(pr.getId() == null ? null : pr.getId().toString())
                .receiver(UserMapper.toGetProfileResponse(pr.getReceiver()))
                .amount(pr.getAmount())
                .status(pr.getStatus())
                .createdAt(pr.getCreatedAt())
                .expiresAt(pr.getExpiresAt())
                .paidAt(pr.getPaidAt())
                .build();
    }
}
