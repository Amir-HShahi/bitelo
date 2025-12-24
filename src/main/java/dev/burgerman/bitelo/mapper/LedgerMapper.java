package dev.burgerman.bitelo.mapper;

import dev.burgerman.bitelo.model.LedgerEntry;
import dev.burgerman.bitelo.model.dto.LedgerResponse;

public abstract class LedgerMapper {
    public static LedgerResponse toLedgerResponse(LedgerEntry entry) {
        if (entry == null)
            return null;

        return LedgerResponse.builder()
                .id(entry.getId() == null ? null : entry.getId().toString())
                .userId(entry.getUser() == null || entry.getUser().getId() == null ? null
                        : entry.getUser().getId().toString())
                .type(entry.getType() == null ? null : entry.getType())
                .amount(entry.getAmount())
                .balanceBefore(entry.getBalanceBefore())
                .balanceAfter(entry.getBalanceAfter())
                .createdAt(entry.getCreatedAt())
                .build();
    }

}
