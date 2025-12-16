package dev.burgerman.bitelo.listener.events;

import dev.burgerman.bitelo.model.DepositTransaction;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DepositConfirmationEvent {
    private final DepositTransaction depositTransaction;
}
