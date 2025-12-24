package dev.burgerman.bitelo.listener;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

import dev.burgerman.bitelo.listener.events.UserCreationEvent;
import dev.burgerman.bitelo.services.AccountBalanceService;
import dev.burgerman.bitelo.services.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserCreationListener {
    private final WalletService walletService;
    private final AccountBalanceService accountBalanceService;  

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserCreatedEvent(UserCreationEvent event) {
        log.info("Received user creation event for userId: {}", event.getUser().getId());
        walletService.createDepositWallet(event.getUser());
        accountBalanceService.createAccountBalance(event.getUser());
    }
}
