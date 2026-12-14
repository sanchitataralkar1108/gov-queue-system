/**
 * Government Office Queue Management System (GovQueue)
 * Data Store & Backend Integration Engine
 * 
 * Architecture:
 * 1. REST API Mode: Communicates with Spring Boot REST Controllers via Fetch API.
 * 2. Offline Client Cache: Synchronizes with client cache when network is offline.
 */

const GovQueueStore = {
  KEYS: {
    OFFICES: "gov_offices_v1",
    APPOINTMENTS: "gov_appointments_v1",
    TOKENS: "gov_tokens_v1",
    COUNTERS: "gov_desk_counters_v1",
    ACTIVE_USER: "gov_active_user_v1"
  },

  backendConnected: false,
  API_BASE: (function() {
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

  async init() {
    // 1. Initialize local cache fallback
    if (!localStorage.getItem(this.KEYS.OFFICES)) {
      localStorage.setItem(this.KEYS.OFFICES, JSON.stringify(DEFAULT_OFFICES));
    }
    if (!localStorage.getItem(this.KEYS.APPOINTMENTS)) {
      localStorage.setItem(this.KEYS.APPOINTMENTS, JSON.stringify(DEFAULT_APPOINTMENTS));
    }
    if (!localStorage.getItem(this.KEYS.TOKENS)) {
      localStorage.setItem(this.KEYS.TOKENS, JSON.stringify(DEFAULT_TOKENS));
    }
    if (!localStorage.getItem(this.KEYS.COUNTERS)) {
      localStorage.setItem(this.KEYS.COUNTERS, JSON.stringify({
        "tehsildar": 105,
        "rto": 302,
        "municipal": 502
      }));
    }

    // 2. Probe Spring Boot Backend
    await this.probeBackend();
  },

  async probeBackend() {
    if (!this.API_BASE) {
      this.backendConnected = false;
      this.renderBackendBadge(false);
      return;
    }
    try {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 1200);
      const res = await fetch(`${this.API_BASE}/offices`, {
        method: "GET",
        signal: controller.signal
      });
      clearTimeout(timeoutId);

      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          this.backendConnected = true;
          localStorage.setItem(this.KEYS.OFFICES, JSON.stringify(json.data));
          console.log("%c[GovQueue] Connected to Spring Boot + H2 Relational Database (" + this.API_BASE + ")", "color: #16a34a; font-weight: bold; font-size: 13px;");
          this.renderBackendBadge(true);
          return;
        }
      }
    } catch (e) {
      // Backend not running yet
    }

    this.backendConnected = false;
    console.log("%c[GovQueue] Operating in Standalone Client Cache mode.", "color: #ca8a04; font-weight: bold;");
    this.renderBackendBadge(false);
  },

  renderBackendBadge(isConnected) {
    // Disabled to preserve official, production-grade interface
  },

  resetData() {
    localStorage.removeItem(this.KEYS.OFFICES);
    localStorage.removeItem(this.KEYS.APPOINTMENTS);
    localStorage.removeItem(this.KEYS.TOKENS);
    localStorage.removeItem(this.KEYS.COUNTERS);
    this.init();
  },

  getOffices() {
    return JSON.parse(localStorage.getItem(this.KEYS.OFFICES) || "[]");
  },

  getOfficeById(officeId) {
    const offices = this.getOffices();
    return offices.find(o => o.id === officeId) || null;
  },

  getAllDesks() {
    const offices = this.getOffices();
    const desks = [];
    offices.forEach(office => {
      if (!office.departments) return;
      office.departments.forEach(dept => {
        if (!dept.desks) return;
        dept.desks.forEach(desk => {
          desks.push({
            ...desk,
            officeId: office.id,
            officeName: office.name,
            deptId: dept.id,
            deptName: dept.name,
            services: dept.services || []
          });
        });
      });
    });
    return desks;
  },

  getDeskById(deskId) {
    const desks = this.getAllDesks();
    return desks.find(d => d.id === deskId) || null;
  },

  getDeskByQr(qrPayload) {
    const desks = this.getAllDesks();
    const cleanPayload = qrPayload.trim().toUpperCase();
    return desks.find(d => d.qrCode.toUpperCase() === cleanPayload || d.id.toUpperCase() === cleanPayload) || null;
  },

  getAppointments() {
    return JSON.parse(localStorage.getItem(this.KEYS.APPOINTMENTS) || "[]");
  },

  createAppointment(data) {
    const appointments = this.getAppointments();
    const randomSuffix = Math.floor(1000 + Math.random() * 9000);
    const dateFormatted = new Date().toISOString().slice(0, 10).replace(/-/g, "");
    const bookingId = `APT-${dateFormatted}-${randomSuffix}`;

    const newAppointment = {
      bookingId,
      citizenName: data.citizenName.trim(),
      phone: data.phone.trim(),
      idNumber: data.idNumber ? data.idNumber.trim() : "N/A",
      officeId: data.officeId,
      deptId: data.deptId,
      deskId: data.deskId,
      serviceName: data.serviceName,
      date: data.date,
      timeSlot: data.timeSlot,
      status: "BOOKED",
      createdAt: new Date().toISOString()
    };

    appointments.unshift(newAppointment);
    localStorage.setItem(this.KEYS.APPOINTMENTS, JSON.stringify(appointments));

    // If Spring Boot backend is connected, persist via REST API
    if (this.backendConnected) {
      fetch(`${this.API_BASE}/appointments`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      }).catch(err => console.warn("[GovQueue] Background REST sync error:", err));
    }

    return newAppointment;
  },

  getTokens() {
    return JSON.parse(localStorage.getItem(this.KEYS.TOKENS) || "[]");
  },

  saveTokens(tokens) {
    localStorage.setItem(this.KEYS.TOKENS, JSON.stringify(tokens));
  },

  generateTokenAtDesk(deskId, citizenName, serviceName, appointmentId = null) {
    const desk = this.getDeskById(deskId);
    if (!desk) throw new Error("Invalid desk ID: " + deskId);

    const tokens = this.getTokens();
    const counters = JSON.parse(localStorage.getItem(this.KEYS.COUNTERS) || "{}");

    const officeCode = desk.officeId === "tehsildar" ? "REV" : (desk.officeId === "rto" ? "RTO" : "MUN");
    const currentCount = counters[desk.officeId] || 100;
    const nextCount = currentCount + 1;
    counters[desk.officeId] = nextCount;
    localStorage.setItem(this.KEYS.COUNTERS, JSON.stringify(counters));

    const tokenId = `${officeCode}-${nextCount}`;

    const newToken = {
      tokenId,
      deskId,
      deptId: desk.deptId,
      officeId: desk.officeId,
      citizenName: citizenName ? citizenName.trim() : "Citizen (Walk-in)",
      serviceName: serviceName || "General Counter Inquiry",
      appointmentId,
      status: "WAITING",
      createdAt: new Date().toISOString()
    };

    tokens.push(newToken);
    this.saveTokens(tokens);

    if (appointmentId) {
      const apts = this.getAppointments();
      const apt = apts.find(a => a.bookingId === appointmentId);
      if (apt) {
        apt.status = "CHECKED_IN";
        apt.tokenId = tokenId;
        localStorage.setItem(this.KEYS.APPOINTMENTS, JSON.stringify(apts));
      }
    }

    // If Spring Boot backend is connected, register check-in via REST API
    if (this.backendConnected) {
      fetch(`${this.API_BASE}/queue/check-in`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          deskQr: desk.qrCode,
          citizenName,
          bookingId: appointmentId,
          serviceName
        })
      }).catch(err => console.warn("[GovQueue] Background check-in REST sync error:", err));
    }

    return newToken;
  },

  getQueueForDesk(deskId) {
    const tokens = this.getTokens().filter(t => t.deskId === deskId);
    const serving = tokens.find(t => t.status === "SERVING") || null;
    const waiting = tokens.filter(t => t.status === "WAITING");
    const completed = tokens.filter(t => t.status === "COMPLETED" || t.status === "NO_SHOW");

    return {
      serving,
      waiting,
      completed,
      totalWaiting: waiting.length
    };
  },

  callNext(deskId) {
    const tokens = this.getTokens();
    
    // Complete existing serving token
    const currentServing = tokens.find(t => t.deskId === deskId && t.status === "SERVING");
    if (currentServing) {
      currentServing.status = "COMPLETED";
      currentServing.completedAt = new Date().toISOString();
    }

    // Call next waiting token
    const nextWaiting = tokens.find(t => t.deskId === deskId && t.status === "WAITING");
    if (nextWaiting) {
      nextWaiting.status = "SERVING";
      nextWaiting.calledAt = new Date().toISOString();
    }

    this.saveTokens(tokens);

    // If backend is active, trigger Spring Boot callNext REST API
    if (this.backendConnected) {
      fetch(`${this.API_BASE}/staff/desk/${encodeURIComponent(deskId)}/call-next`, {
        method: "POST"
      }).catch(err => console.warn("[GovQueue] Background call-next REST sync error:", err));
    }

    return {
      previousCompleted: currentServing,
      nowServing: nextWaiting
    };
  },

  completeCurrentService(deskId) {
    const tokens = this.getTokens();
    const currentServing = tokens.find(t => t.deskId === deskId && t.status === "SERVING");
    if (currentServing) {
      currentServing.status = "COMPLETED";
      currentServing.completedAt = new Date().toISOString();
      this.saveTokens(tokens);

      if (this.backendConnected) {
        fetch(`${this.API_BASE}/staff/desk/${encodeURIComponent(deskId)}/complete`, {
          method: "POST"
        }).catch(err => console.warn("[GovQueue] Background complete REST sync error:", err));
      }

      return currentServing;
    }
    return null;
  },

  getTokenStatus(tokenId) {
    const tokens = this.getTokens();
    const token = tokens.find(t => t.tokenId.toUpperCase() === tokenId.toUpperCase());
    if (!token) return null;

    const desk = this.getDeskById(token.deskId);
    const deskQueue = this.getQueueForDesk(token.deskId);

    let peopleAhead = 0;
    if (token.status === "WAITING") {
      const waitingList = deskQueue.waiting;
      const myIndex = waitingList.findIndex(t => t.tokenId === token.tokenId);
      peopleAhead = myIndex >= 0 ? myIndex : 0;
    }

    const estimatedWaitMinutes = token.status === "SERVING" ? 0 : (peopleAhead + 1) * 8;

    return {
      token,
      desk,
      currentServing: deskQueue.serving,
      peopleAhead,
      estimatedWaitMinutes,
      status: token.status
    };
  },

  getAdminStats() {
    const tokens = this.getTokens();
    const apts = this.getAppointments();
    const desks = this.getAllDesks();

    const totalWaiting = tokens.filter(t => t.status === "WAITING").length;
    const totalServing = tokens.filter(t => t.status === "SERVING").length;
    const totalCompleted = tokens.filter(t => t.status === "COMPLETED").length;
    const totalTokensToday = tokens.length;

    const deskStats = desks.map(desk => {
      const q = this.getQueueForDesk(desk.id);
      return {
        ...desk,
        currentServingToken: q.serving ? q.serving.tokenId : "IDLE",
        waitingCount: q.waiting.length,
        completedCount: q.completed.length
      };
    });

    return {
      totalAppointments: apts.length,
      totalTokensToday,
      totalWaiting,
      totalServing,
      totalCompleted,
      activeDesksCount: desks.length,
      averageWaitMinutes: 12,
      deskStats
    };
  }
};

// Initialize on DOM load
if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", () => GovQueueStore.init());
} else {
  GovQueueStore.init();
}
