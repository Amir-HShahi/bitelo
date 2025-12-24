package dev.burgerman.bitelo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dev.burgerman.bitelo.model.Chat;
import dev.burgerman.bitelo.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatRepo extends JpaRepository<Chat, UUID> {

    Optional<Chat> findByIdAndUser(UUID id, User user);

    List<Chat> findByUserOrderByUpdatedAtDesc(User user);

    List<Chat> findByUserAndContextOrderByUpdatedAtDesc(User user, String context);

    void deleteByIdAndUser(UUID id, User user);
}
