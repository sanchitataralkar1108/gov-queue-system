package com.govqueue.controller;

import com.govqueue.dto.ApiResponse;
import com.govqueue.dto.AppointmentRequest;
import com.govqueue.entity.Appointment;
import com.govqueue.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller exposing Citizen Appointment Booking and retrieval endpoints.
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Appointment>> bookAppointment(@Valid @RequestBody AppointmentRequest request) {
        Appointment savedAppointment = appointmentService.bookAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Appointment confirmed successfully", savedAppointment));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Appointment>>> getAllAppointments(
            @RequestParam(required = false, defaultValue = "ALL") String office) {
        return ResponseEntity.ok(ApiResponse.ok("Appointments retrieved", appointmentService.getAllAppointments(office)));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<ApiResponse<Appointment>> getAppointment(@PathVariable String bookingId) {
        return ResponseEntity.ok(ApiResponse.ok("Appointment found", appointmentService.getAppointmentByBookingId(bookingId)));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<Appointment>> cancelAppointment(@PathVariable String bookingId) {
        return ResponseEntity.ok(ApiResponse.ok("Appointment cancelled", appointmentService.cancelAppointment(bookingId)));
    }
}
