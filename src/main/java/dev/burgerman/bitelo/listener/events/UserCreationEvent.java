package dev.burgerman.bitelo.listener.events;

import dev.burgerman.bitelo.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class UserCreationEvent {
    private final User user;
}
