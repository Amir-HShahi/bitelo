package dev.burgerman.bitelo.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String id) throws UsernameNotFoundException {
        log.info("Finding a user with username: {}", id);
        Optional<User> optionalUser = userRepo.findById(UUID.fromString(id));

        if (optionalUser.isEmpty()) {
            log.warn("Couldn't find a user with username: {}", id);
            throw new UsernameNotFoundException(id);
        }

        return optionalUser.get();
    }
}
