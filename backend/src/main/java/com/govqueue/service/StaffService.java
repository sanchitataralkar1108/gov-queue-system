package com.govqueue.service;

import com.govqueue.entity.Desk;
import com.govqueue.entity.QueueToken;
import com.govqueue.entity.TokenStatus;
import com.govqueue.repository.DeskRepository;
import com.govqueue.repository.QueueTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service managing Staff Counter operations (Call Next Token, Complete Service).
 */
@Service
public class StaffService {

    private final QueueTokenRepository tokenRepository;
    private final DeskRepository deskRepository;

    public StaffService(QueueTokenRepository tokenRepository, DeskRepository deskRepository) {
        this.tokenRepository = tokenRepository;
        this.deskRepository = deskRepository;
    }

    /**
     * Advance Queue: Complete current citizen (if any) and call the next waiting citizen.
     */
    @Transactional
    public QueueToken callNext(String deskId) {
        Desk desk = deskRepository.findById(deskId)
                .orElseThrow(() -> new IllegalArgumentException("Desk '" + deskId + "' not found."));

        // 1. Mark existing SERVING token as COMPLETED
        Optional<QueueToken> currentServingOpt = tokenRepository.findFirstByDeskIdAndStatusOrderByCreatedAtAsc(
                deskId, TokenStatus.SERVING
        );
        if (currentServingOpt.isPresent()) {
            QueueToken current = currentServingOpt.get();
            current.setStatus(TokenStatus.COMPLETED);
            current.setCompletedAt(LocalDateTime.now());
            tokenRepository.save(current);
        }

        // 2. Fetch the oldest WAITING token for this desk
        Optional<QueueToken> nextWaitingOpt = tokenRepository.findFirstByDeskIdAndStatusOrderByCreatedAtAsc(
                deskId, TokenStatus.WAITING
        );

        if (nextWaitingOpt.isPresent()) {
            QueueToken nextToken = nextWaitingOpt.get();
            nextToken.setStatus(TokenStatus.SERVING);
            nextToken.setCalledAt(LocalDateTime.now());
            QueueToken saved = tokenRepository.save(nextToken);

            desk.setCurrentServingToken(saved.getTokenId());
            deskRepository.save(desk);

            return saved;
        } else {
            // Queue is empty
            desk.setCurrentServingToken("IDLE");
            deskRepository.save(desk);
            return null;
        }
    }

    /**
     * Mark the currently serving citizen as COMPLETED without immediately calling the next.
     */
    @Transactional
    public QueueToken completeCurrentService(String deskId) {
        Desk desk = deskRepository.findById(deskId)
                .orElseThrow(() -> new IllegalArgumentException("Desk '" + deskId + "' not found."));

        Optional<QueueToken> currentServingOpt = tokenRepository.findFirstByDeskIdAndStatusOrderByCreatedAtAsc(
                deskId, TokenStatus.SERVING
        );

        if (currentServingOpt.isPresent()) {
            QueueToken current = currentServingOpt.get();
            current.setStatus(TokenStatus.COMPLETED);
            current.setCompletedAt(LocalDateTime.now());
            QueueToken saved = tokenRepository.save(current);

            desk.setCurrentServingToken("IDLE");
            deskRepository.save(desk);

            return saved;
        }

        return null;
    }
}
