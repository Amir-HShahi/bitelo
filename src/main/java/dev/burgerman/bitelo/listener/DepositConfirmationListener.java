package dev.burgerman.bitelo.listener;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import dev.burgerman.bitelo.listener.events.DepositConfirmationEvent;
import dev.burgerman.bitelo.services.AccountBalanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DepositConfirmationListener {
    private final AccountBalanceService accountBalanceService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleDepositConfirmationEvent(DepositConfirmationEvent event) {
        log.info("Received deposit confirmation event for txId: {}", event.getDepositTransaction().getTxId());
        accountBalanceService.creditDeposit(event.getDepositTransaction());
    }
}
