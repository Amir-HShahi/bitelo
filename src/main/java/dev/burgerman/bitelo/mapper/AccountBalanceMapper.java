package dev.burgerman.bitelo.mapper;

import dev.burgerman.bitelo.model.AccountBalance;
import dev.burgerman.bitelo.model.dto.AccountBalanceResponse;

public final class AccountBalanceMapper {
    private AccountBalanceMapper() {
    }

    public static AccountBalanceResponse toAccountBalanceResponse(AccountBalance accountBalance) {
        if (accountBalance == null)
            return null;
        return new AccountBalanceResponse(
                accountBalance.getBalance(),
                accountBalance.getUpdatedAt());
    }
}