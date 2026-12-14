package com.govqueue.controller;

import com.govqueue.dto.ApiResponse;
import com.govqueue.entity.Desk;
import com.govqueue.entity.GovernmentOffice;
import com.govqueue.service.OfficeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller exposing Government Office, Department and Desk information.
 */
@RestController
@RequestMapping("/api")
public class OfficeController {

    private final OfficeService officeService;

    public OfficeController(OfficeService officeService) {
        this.officeService = officeService;
    }

    @GetMapping("/offices")
    public ResponseEntity<ApiResponse<List<GovernmentOffice>>> getAllOffices() {
        return ResponseEntity.ok(ApiResponse.ok("Offices fetched successfully", officeService.getAllOffices()));
    }

    @GetMapping("/offices/{id}")
    public ResponseEntity<ApiResponse<GovernmentOffice>> getOfficeById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Office fetched successfully", officeService.getOfficeById(id)));
    }

    @GetMapping("/desks")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllDesks() {
        return ResponseEntity.ok(ApiResponse.ok("Desks fetched successfully", officeService.getAllDesks()));
    }

    @GetMapping("/desks/{id}")
    public ResponseEntity<ApiResponse<Desk>> getDeskById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Desk fetched successfully", officeService.getDeskById(id)));
    }

    @GetMapping("/desks/qr/{qrCode}")
    public ResponseEntity<ApiResponse<Desk>> getDeskByQr(@PathVariable String qrCode) {
        return ResponseEntity.ok(ApiResponse.ok("Desk found by QR", officeService.getDeskByQr(qrCode)));
    }
}
