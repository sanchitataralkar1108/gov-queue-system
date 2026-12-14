package com.govqueue.service;

import com.govqueue.dto.CheckInRequest;
import com.govqueue.dto.DeskQueueResponse;
import com.govqueue.dto.TokenStatusResponse;
import com.govqueue.entity.*;
import com.govqueue.repository.AppointmentRepository;
import com.govqueue.repository.DeskRepository;
import com.govqueue.repository.QueueTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Core Service handling Desk QR check-in, Token generation,
 * Wait-time estimation, and Queue positioning.
 */
@Service
public class QueueService {

    private final QueueTokenRepository tokenRepository;
    private final DeskRepository deskRepository;
    private final AppointmentRepository appointmentRepository;

    public QueueService(QueueTokenRepository tokenRepository,
                        DeskRepository deskRepository,
                        AppointmentRepository appointmentRepository) {
        this.tokenRepository = tokenRepository;
        this.deskRepository = deskRepository;
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Desk QR Check-In & Token Generation
     * Rule: Permanent Desk QR is scanned. Backend verifies eligibility and issues ONE sequential token.
     */
    @Transactional
    public synchronized QueueToken checkInAtDesk(CheckInRequest request) {
        String deskQr = request.getDeskQr() != null ? request.getDeskQr().trim() : "";

        // 1. Locate the physical desk by its official QR Code (or desk ID)
        Desk desk = deskRepository.findByQrCodeIgnoreCase(deskQr)
                .or(() -> deskRepository.findById(deskQr))
                .orElseThrow(() -> new IllegalArgumentException("Invalid QR Code: '" + deskQr + "'. Desk not found."));

        String citizenName = (request.getCitizenName() != null && !request.getCitizenName().isBlank())
                ? request.getCitizenName().trim()
                : "Citizen (Walk-in)";

        String serviceName = (request.getServiceName() != null && !request.getServiceName().isBlank())
                ? request.getServiceName().trim()
                : "General Public Counter";

        Appointment linkedAppointment = null;

        // 2. If citizen provided an appointment booking reference, verify it
        if (request.getBookingId() != null && !request.getBookingId().isBlank()) {
            Optional<Appointment> aptOpt = appointmentRepository.findByBookingId(request.getBookingId().trim().toUpperCase());
            if (aptOpt.isPresent()) {
                linkedAppointment = aptOpt.get();

                // Prevent duplicate check-in rule:
                if (linkedAppointment.getStatus() == AppointmentStatus.CHECKED_IN && linkedAppointment.getTokenId() != null) {
                    throw new IllegalStateException("Appointment " + linkedAppointment.getBookingId()
                            + " has already checked in! Active Token: " + linkedAppointment.getTokenId());
                }

                citizenName = linkedAppointment.getCitizenName();
                serviceName = linkedAppointment.getServiceName();
            }
        }

        // 3. Generate sequential token ID (e.g. REV-105, RTO-302, MUN-503)
        String officeCode = "GOV";
        String officeId = "general";
        String deptId = "general";

        if (desk.getOffice() != null) {
            officeCode = desk.getOffice().getCode();
            officeId = desk.getOffice().getId();
        }
        if (desk.getDepartment() != null) {
            deptId = desk.getDepartment().getId();
        }

        long count = tokenRepository.countByOfficeId(officeId);
        int baseNumber = officeCode.equalsIgnoreCase("REV") ? 100 : (officeCode.equalsIgnoreCase("RTO") ? 300 : 500);
        String tokenId = officeCode + "-" + (baseNumber + count + 1);

        // 4. Create and save new WAITING token
        QueueToken token = new QueueToken(
                tokenId,
                desk.getId(),
                officeId,
                deptId,
                citizenName,
                serviceName,
                linkedAppointment != null ? linkedAppointment.getBookingId() : null
        );

        QueueToken savedToken = tokenRepository.save(token);

        // 5. Update appointment status to CHECKED_IN
        if (linkedAppointment != null) {
            linkedAppointment.setStatus(AppointmentStatus.CHECKED_IN);
            linkedAppointment.setTokenId(savedToken.getTokenId());
            appointmentRepository.save(linkedAppointment);
        }

        return savedToken;
    }

    /**
     * Calculates real-time position, people ahead, and estimated wait minutes for a citizen's token.
     */
    @Transactional(readOnly = true)
    public TokenStatusResponse getTokenStatus(String tokenId) {
        QueueToken token = tokenRepository.findByTokenIdIgnoreCase(tokenId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Token '" + tokenId + "' was not found."));

        Desk desk = deskRepository.findById(token.getDeskId()).orElse(null);

        // Find currently SERVING token at this desk
        QueueToken currentServing = tokenRepository.findFirstByDeskIdAndStatusOrderByCreatedAtAsc(
                token.getDeskId(), TokenStatus.SERVING
        ).orElse(null);

        long peopleAhead = 0;
        long estimatedWaitMinutes = 0;

        if (token.getStatus() == TokenStatus.WAITING) {
            // Count WAITING tokens created before this one for the same desk (FIFO order)
            peopleAhead = tokenRepository.countByDeskIdAndStatusAndCreatedAtBefore(
                    token.getDeskId(), TokenStatus.WAITING, token.getCreatedAt()
            );

            // Wait time formula: (peopleAhead + 1) * 8 minutes average counter time
            estimatedWaitMinutes = (peopleAhead + 1) * 8;
        } else if (token.getStatus() == TokenStatus.SERVING) {
            peopleAhead = 0;
            estimatedWaitMinutes = 0;
        }

        return new TokenStatusResponse(
                token,
                desk,
                currentServing,
                peopleAhead,
                estimatedWaitMinutes,
                token.getStatus()
        );
    }

    /**
     * Returns full queue details for a specific desk (used by Staff Operator Console).
     */
    @Transactional(readOnly = true)
    public DeskQueueResponse getQueueForDesk(String deskId) {
        Desk desk = deskRepository.findById(deskId)
                .orElseThrow(() -> new IllegalArgumentException("Desk '" + deskId + "' not found."));

        QueueToken serving = tokenRepository.findFirstByDeskIdAndStatusOrderByCreatedAtAsc(
                deskId, TokenStatus.SERVING
        ).orElse(null);

        List<QueueToken> waiting = tokenRepository.findByDeskIdAndStatusOrderByCreatedAtAsc(
                deskId, TokenStatus.WAITING
        );

        List<QueueToken> completed = tokenRepository.findByDeskIdOrderByCreatedAtDesc(deskId)
                .stream()
                .filter(t -> t.getStatus() == TokenStatus.COMPLETED)
                .toList();

        return new DeskQueueResponse(
                desk,
                serving,
                waiting,
                completed,
                waiting.size(),
                completed.size()
        );
    }
}
