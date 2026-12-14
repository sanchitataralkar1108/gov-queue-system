package com.govqueue.controller;

import com.govqueue.dto.ApiResponse;
import com.govqueue.dto.CheckInRequest;
import com.govqueue.dto.DeskQueueResponse;
import com.govqueue.dto.TokenStatusResponse;
import com.govqueue.entity.QueueToken;
import com.govqueue.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller exposing Live Queue, QR Check-In, and Citizen Token Tracking.
 */
@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    /**
     * Called when citizen physically scans Desk QR code.
     */
    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<QueueToken>> checkInAtDesk(@Valid @RequestBody CheckInRequest request) {
        QueueToken token = queueService.checkInAtDesk(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Desk QR Verified! Token issued successfully.", token));
    }

    /**
     * Called by citizen's live tracking ticker (auto-refreshed every few seconds).
     */
    @GetMapping("/token/{tokenId}")
    public ResponseEntity<ApiResponse<TokenStatusResponse>> getLiveTokenStatus(@PathVariable String tokenId) {
        TokenStatusResponse status = queueService.getTokenStatus(tokenId);
        return ResponseEntity.ok(ApiResponse.ok("Live token status retrieved", status));
    }

    /**
     * Returns the full queue status for a desk.
     */
    @GetMapping("/desk/{deskId}")
    public ResponseEntity<ApiResponse<DeskQueueResponse>> getDeskQueue(@PathVariable String deskId) {
        DeskQueueResponse response = queueService.getQueueForDesk(deskId);
        return ResponseEntity.ok(ApiResponse.ok("Desk queue retrieved", response));
    }
}
