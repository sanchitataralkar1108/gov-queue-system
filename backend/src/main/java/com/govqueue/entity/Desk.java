package com.govqueue.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

/**
 * Entity representing a physical counter/desk at a Government Office.
 * Notice: ONE unique, permanent QR Code belongs to each Desk.
 */
@Entity
@Table(name = "desks")
public class Desk {

    @Id
    private String id; // e.g., 'desk-1'

    @Column(nullable = false)
    private String name;

    private String officerName;

    private String officerDesignation;

    @Column(nullable = false, unique = true)
    private String qrCode; // e.g., 'GOV-TEH-DESK-01'

    private String currentServingToken;

    private String status = "ACTIVE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    @JsonBackReference(value = "dept-desk")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private GovernmentOffice office;

    public Desk() {}

    public Desk(String id, String name, String officerName, String officerDesignation, String qrCode, Department department, GovernmentOffice office) {
        this.id = id;
        this.name = name;
        this.officerName = officerName;
        this.officerDesignation = officerDesignation;
        this.qrCode = qrCode;
        this.department = department;
        this.office = office;
        this.status = "ACTIVE";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOfficerName() {
        return officerName;
    }

    public void setOfficerName(String officerName) {
        this.officerName = officerName;
    }

    public String getOfficerDesignation() {
        return officerDesignation;
    }

    public void setOfficerDesignation(String officerDesignation) {
        this.officerDesignation = officerDesignation;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getCurrentServingToken() {
        return currentServingToken;
    }

    public void setCurrentServingToken(String currentServingToken) {
        this.currentServingToken = currentServingToken;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public GovernmentOffice getOffice() {
        return office;
    }

    public void setOffice(GovernmentOffice office) {
        this.office = office;
    }
}
