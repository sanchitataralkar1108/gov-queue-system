package com.govqueue.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing an active or completed electronic queue token.
 * Generated automatically upon verified Desk QR scan.
 */
@Entity
@Table(name = "queue_tokens")
public class QueueToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String tokenId; // e.g., 'REV-105', 'RTO-302'

    @Column(nullable = false)
    private String deskId;

    @Column(nullable = false)
    private String officeId;

    @Column(nullable = false)
    private String deptId;

    @Column(nullable = false)
    private String citizenName;

    @Column(nullable = false)
    private String serviceName;

    private String appointmentId; // Optional: linked appointment booking ID

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TokenStatus status = TokenStatus.WAITING;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime calledAt;

    private LocalDateTime completedAt;

    public QueueToken() {}

    public QueueToken(String tokenId, String deskId, String officeId, String deptId,
                      String citizenName, String serviceName, String appointmentId) {
        this.tokenId = tokenId;
        this.deskId = deskId;
        this.officeId = officeId;
        this.deptId = deptId;
        this.citizenName = citizenName;
        this.serviceName = serviceName;
        this.appointmentId = appointmentId;
        this.status = TokenStatus.WAITING;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getDeskId() {
        return deskId;
    }

    public void setDeskId(String deskId) {
        this.deskId = deskId;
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

    public String getCitizenName() {
        return citizenName;
    }

    public void setCitizenName(String citizenName) {
        this.citizenName = citizenName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCalledAt() {
        return calledAt;
    }

    public void setCalledAt(LocalDateTime calledAt) {
        this.calledAt = calledAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
