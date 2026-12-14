package com.govqueue.repository;

import com.govqueue.entity.QueueToken;
import com.govqueue.entity.TokenStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QueueTokenRepository extends JpaRepository<QueueToken, Long> {

    Optional<QueueToken> findByTokenIdIgnoreCase(String tokenId);

    Optional<QueueToken> findFirstByDeskIdAndStatusOrderByCreatedAtAsc(String deskId, TokenStatus status);

    List<QueueToken> findByDeskIdAndStatusOrderByCreatedAtAsc(String deskId, TokenStatus status);

    List<QueueToken> findByDeskIdOrderByCreatedAtDesc(String deskId);

    List<QueueToken> findByDeskId(String deskId);

    long countByDeskIdAndStatus(String deskId, TokenStatus status);

    long countByStatus(TokenStatus status);

    // Dynamic calculation: count people ahead of this token
    long countByDeskIdAndStatusAndCreatedAtBefore(String deskId, TokenStatus status, LocalDateTime createdAt);

    // For token sequence generation
    long countByOfficeId(String officeId);
}
