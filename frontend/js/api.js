/**
 * Government Office Queue Management System (GovQueue)
 * REST API Client (Fetch API Connector for Spring Boot Backend)
 *
 * Base Endpoint: http://localhost:8080/api
 */
const GovApi = {
  BASE_URL: (function() {
    if (typeof window === "undefined" || !window.location) return "http://localhost:8080/api";
    var customUrl = localStorage.getItem("gov_api_url");
    if (customUrl) return customUrl.replace(/\/$/, "");
    var host = window.location.hostname || "localhost";
    var port = window.location.port;
    var proto = window.location.protocol;
    if (port === "8080" || host.endsWith(".loca.lt")) {
      return window.location.origin + "/api";
    }
    var isLocal = host === "localhost" || host === "127.0.0.1" || host.startsWith("192.168.") || host.startsWith("10.");
    if (isLocal && proto === "http:") {
      return "http://" + host + ":8080/api";
    }
    return null;
  })(),
  isBackendAvailable: false,

  /**
   * Health check to detect if the Spring Boot backend is active.
   */
  async checkBackendConnection() {
    if (!this.BASE_URL) {
      this.isBackendAvailable = false;
      return false;
    }
    try {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 1200);
      const res = await fetch(`${this.BASE_URL}/offices`, {
        method: "GET",
        signal: controller.signal
      });
      clearTimeout(timeoutId);
      this.isBackendAvailable = res.ok;
    } catch (err) {
      this.isBackendAvailable = false;
    }
    return this.isBackendAvailable;
  },

  // -----------------------------------------------------------------
  // 1. Authentication APIs
  // -----------------------------------------------------------------
  async login(email, password) {
    if (!this.BASE_URL) throw new Error("BACKEND_OFFLINE");
    const res = await fetch(`${this.BASE_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password })
    });
    return await res.json();
  },

  async register(data) {
    if (!this.BASE_URL) throw new Error("BACKEND_OFFLINE");
    const res = await fetch(`${this.BASE_URL}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data)
    });
    return await res.json();
  },

  // -----------------------------------------------------------------
  // 2. Office, Department & Desk APIs
  // -----------------------------------------------------------------
  async getOffices() {
    const res = await fetch(`${this.BASE_URL}/offices`);
    return await res.json();
  },

  async getAllDesks() {
    const res = await fetch(`${this.BASE_URL}/desks`);
    return await res.json();
  },

  async getDeskByQr(qrCode) {
    const res = await fetch(`${this.BASE_URL}/desks/qr/${encodeURIComponent(qrCode)}`);
    return await res.json();
  },

  // -----------------------------------------------------------------
  // 3. Appointment APIs
  // -----------------------------------------------------------------
  async createAppointment(data) {
    const res = await fetch(`${this.BASE_URL}/appointments`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data)
    });
    return await res.json();
  },

  async getAppointments(officeFilter = "ALL") {
    const res = await fetch(`${this.BASE_URL}/appointments?office=${encodeURIComponent(officeFilter)}`);
    return await res.json();
  },

  async cancelAppointment(bookingId) {
    const res = await fetch(`${this.BASE_URL}/appointments/${encodeURIComponent(bookingId)}/cancel`, {
      method: "POST"
    });
    return await res.json();
  },

  // -----------------------------------------------------------------
  // 4. Desk QR Check-In & Token Generation
  // -----------------------------------------------------------------
  async checkInAtDesk(deskQr, citizenName, bookingId, serviceName) {
    const res = await fetch(`${this.BASE_URL}/queue/check-in`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        deskQr,
        citizenName,
        bookingId: bookingId || null,
        serviceName: serviceName || null
      })
    });
    return await res.json();
  },

  async getTokenStatus(tokenId) {
    const res = await fetch(`${this.BASE_URL}/queue/token/${encodeURIComponent(tokenId)}`);
    return await res.json();
  },

  async getDeskQueue(deskId) {
    const res = await fetch(`${this.BASE_URL}/queue/desk/${encodeURIComponent(deskId)}`);
    return await res.json();
  },

  // -----------------------------------------------------------------
  // 5. Staff Counter Console APIs
  // -----------------------------------------------------------------
  async callNext(deskId) {
    const res = await fetch(`${this.BASE_URL}/staff/desk/${encodeURIComponent(deskId)}/call-next`, {
      method: "POST"
    });
    return await res.json();
  },

  async completeCurrentService(deskId) {
    const res = await fetch(`${this.BASE_URL}/staff/desk/${encodeURIComponent(deskId)}/complete`, {
      method: "POST"
    });
    return await res.json();
  },

  // -----------------------------------------------------------------
  // 6. Admin Analytics APIs
  // -----------------------------------------------------------------
  async getAdminStats() {
    const res = await fetch(`${this.BASE_URL}/admin/stats`);
    return await res.json();
  }
};
