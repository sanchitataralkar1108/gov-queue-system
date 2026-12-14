package com.govqueue.controller;

import com.govqueue.dto.ApiResponse;
import com.govqueue.dto.DeskQueueResponse;
import com.govqueue.entity.QueueToken;
import com.govqueue.service.QueueService;
import com.govqueue.service.StaffService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller exposing Desk Operator operations for Staff.
 */
@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;
    private final QueueService queueService;

    public StaffController(StaffService staffService, QueueService queueService) {
        this.staffService = staffService;
        this.queueService = queueService;
    }

    @GetMapping("/desk/{deskId}")
    public ResponseEntity<ApiResponse<DeskQueueResponse>> getDeskQueue(@PathVariable String deskId) {
        DeskQueueResponse response = queueService.getQueueForDesk(deskId);
        return ResponseEntity.ok(ApiResponse.ok("Desk queue retrieved", response));
    }

    @PostMapping("/desk/{deskId}/call-next")
    public ResponseEntity<ApiResponse<QueueToken>> callNextToken(@PathVariable String deskId) {
        QueueToken nextToken = staffService.callNext(deskId);
        String message = nextToken != null
                ? "Called Token " + nextToken.getTokenId() + " to counter."
                : "Queue is clear! No citizens currently waiting.";
        return ResponseEntity.ok(ApiResponse.ok(message, nextToken));
    }

    @PostMapping("/desk/{deskId}/complete")
    public ResponseEntity<ApiResponse<QueueToken>> completeService(@PathVariable String deskId) {
        QueueToken completed = staffService.completeCurrentService(deskId);
        String message = completed != null
                ? "Service completed for Token " + completed.getTokenId()
                : "No citizen currently being served at this counter.";
        return ResponseEntity.ok(ApiResponse.ok(message, completed));
    }
}
