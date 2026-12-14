package com.govqueue.service;

import com.govqueue.dto.AppointmentRequest;
import com.govqueue.entity.Appointment;
import com.govqueue.entity.AppointmentStatus;
import com.govqueue.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * Service managing citizen appointment scheduling.
 */
@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final Random random = new Random();

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public Appointment bookAppointment(AppointmentRequest request) {
        // Generate memorable booking ID: APT-YYYYMMDD-XXXX (e.g., APT-20261102-4821)
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomSuffix = 1000 + random.nextInt(9000);
        String bookingId = "APT-" + dateStr + "-" + randomSuffix;

        Appointment appointment = new Appointment(
                bookingId,
                request.getCitizenName().trim(),
                request.getPhone().trim(),
                request.getIdNumber(),
                request.getOfficeId(),
                request.getDeptId(),
                request.getDeskId() != null ? request.getDeskId() : "desk-1",
                request.getServiceName(),
                request.getDate(),
                request.getTimeSlot()
        );

        return appointmentRepository.save(appointment);
    }

    @Transactional(readOnly = true)
    public Appointment getAppointmentByBookingId(String bookingId) {
        return appointmentRepository.findByBookingId(bookingId.trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Appointment with booking ID '" + bookingId + "' not found."));
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments(String officeFilter) {
        if (officeFilter != null && !officeFilter.equalsIgnoreCase("ALL") && !officeFilter.isBlank()) {
            return appointmentRepository.findByOfficeId(officeFilter.trim());
        }
        return appointmentRepository.findAll();
    }

    @Transactional
    public Appointment cancelAppointment(String bookingId) {
        Appointment apt = getAppointmentByBookingId(bookingId);
        if (apt.getStatus() == AppointmentStatus.CHECKED_IN) {
            throw new IllegalStateException("Cannot cancel an appointment that has already checked in at the desk.");
        }
        apt.setStatus(AppointmentStatus.CANCELLED);
        return appointmentRepository.save(apt);
    }
}
