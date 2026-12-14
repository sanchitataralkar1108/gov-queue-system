package com.govqueue.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a Citizen's advance appointment booking.
 * Note: An appointment does NOT have a QR code. The citizen visits the office
 * and scans the permanent DESK QR code to check in and receive a QueueToken.
 */
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String bookingId;

    @Column(nullable = false)
    private String citizenName;

    @Column(nullable = false)
    private String phone;

    private String idNumber;

    @Column(nullable = false)
    private String officeId;

    @Column(nullable = false)
    private String deptId;

    @Column(nullable = false)
    private String deskId;

    @Column(nullable = false)
    private String serviceName;

    @Column(nullable = false)
    private String appointmentDate; // YYYY-MM-DD

    @Column(nullable = false)
    private String timeSlot; // e.g., "10:30 AM - 11:00 AM"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    private String tokenId; // Assigned upon desk check-in

    private LocalDateTime createdAt = LocalDateTime.now();

    public Appointment() {}

    public Appointment(String bookingId, String citizenName, String phone, String idNumber,
                       String officeId, String deptId, String deskId, String serviceName,
                       String appointmentDate, String timeSlot) {
        this.bookingId = bookingId;
        this.citizenName = citizenName;
        this.phone = phone;
        this.idNumber = idNumber;
        this.officeId = officeId;
        this.deptId = deptId;
        this.deskId = deskId;
        this.serviceName = serviceName;
        this.appointmentDate = appointmentDate;
        this.timeSlot = timeSlot;
        this.status = AppointmentStatus.BOOKED;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getCitizenName() {
        return citizenName;
    }

    public void setCitizenName(String citizenName) {
        this.citizenName = citizenName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getOfficeId() {
        return officeId;
    }

    public void setOfficeId(String officeId) {
        this.officeId = officeId;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    public String getDeskId() {
        return deskId;
    }

    public void setDeskId(String deskId) {
        this.deskId = deskId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
