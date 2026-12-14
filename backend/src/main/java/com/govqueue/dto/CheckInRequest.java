package com.govqueue.dto;

import jakarta.validation.constraints.NotBlank;

public class CheckInRequest {

    @NotBlank(message = "Desk QR code or Desk ID is required")
    private String deskQr;

    private String citizenName;

    private String bookingId; // Optional: linked appointment booking ID

    private String serviceName;

    public CheckInRequest() {}

    public CheckInRequest(String deskQr, String citizenName, String bookingId, String serviceName) {
        this.deskQr = deskQr;
        this.citizenName = citizenName;
        this.bookingId = bookingId;
        this.serviceName = serviceName;
    }

    public String getDeskQr() {
        return deskQr;
    }

    public void setDeskQr(String deskQr) {
        this.deskQr = deskQr;
    }

    public String getCitizenName() {
        return citizenName;
    }

    public void setCitizenName(String citizenName) {
        this.citizenName = citizenName;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }
}
