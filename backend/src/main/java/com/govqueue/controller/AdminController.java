package com.govqueue.controller;

import com.govqueue.dto.AdminStatsResponse;
import com.govqueue.dto.ApiResponse;
import com.govqueue.entity.Appointment;
import com.govqueue.service.AdminService;
import com.govqueue.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller exposing Executive Administration and Queue Oversight APIs.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AppointmentService appointmentService;

    public AdminController(AdminService adminService, AppointmentService appointmentService) {
        this.adminService = adminService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.ok("Admin stats retrieved", adminService.getDashboardStats()));
    }

    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<List<Appointment>>> getAppointments(
            @RequestParam(required = false, defaultValue = "ALL") String office) {
        return ResponseEntity.ok(ApiResponse.ok("Appointments retrieved", appointmentService.getAllAppointments(office)));
    }
}
