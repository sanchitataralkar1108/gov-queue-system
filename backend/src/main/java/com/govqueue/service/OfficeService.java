package com.govqueue.service;

import com.govqueue.entity.Desk;
import com.govqueue.entity.GovernmentOffice;
import com.govqueue.repository.DeskRepository;
import com.govqueue.repository.OfficeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service managing Government Offices, Departments, Desks, and QR Codes.
 */
@Service
public class OfficeService {

    private final OfficeRepository officeRepository;
    private final DeskRepository deskRepository;

    public OfficeService(OfficeRepository officeRepository, DeskRepository deskRepository) {
        this.officeRepository = officeRepository;
        this.deskRepository = deskRepository;
    }

    @Transactional(readOnly = true)
    public List<GovernmentOffice> getAllOffices() {
        return officeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public GovernmentOffice getOfficeById(String id) {
        return officeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Office with ID '" + id + "' not found."));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllDesks() {
        List<Desk> desks = deskRepository.findAll();
        return desks.stream().map(desk -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", desk.getId());
            map.put("name", desk.getName());
            map.put("officerName", desk.getOfficerName());
            map.put("officerDesignation", desk.getOfficerDesignation());
            map.put("qrCode", desk.getQrCode());
            map.put("status", desk.getStatus());
            map.put("currentServingToken", desk.getCurrentServingToken());
            if (desk.getOffice() != null) {
                map.put("officeId", desk.getOffice().getId());
                map.put("officeName", desk.getOffice().getName());
            }
            if (desk.getDepartment() != null) {
                map.put("deptId", desk.getDepartment().getId());
                map.put("deptName", desk.getDepartment().getName());
                map.put("services", desk.getDepartment().getServices());
            }
            return map;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Desk getDeskById(String id) {
        return deskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Desk with ID '" + id + "' not found."));
    }

    @Transactional(readOnly = true)
    public Desk getDeskByQr(String qrCode) {
        return deskRepository.findByQrCodeIgnoreCase(qrCode.trim())
                .orElseThrow(() -> new IllegalArgumentException("No registered desk found matching QR code: " + qrCode));
    }
}
