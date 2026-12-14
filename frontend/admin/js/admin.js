/**
 * Government Office Queue Management System (GovQueue)
 * Administrator Executive Dashboard Controller
 */

function initAdminDashboard() {
  const adminUser = JSON.parse(sessionStorage.getItem("gov_admin_user") || "null");
  if (!adminUser) {
    alert("⚠️ Access Restricted: Please log in as an authorized System Administrator.");
    window.location.href = "index.html";
    return;
  }

  renderAdminOverview();

  // Filter listener for appointments
  const officeFilter = document.getElementById("adminOfficeFilter");
  if (officeFilter) {
    officeFilter.addEventListener("change", (e) => {
      renderAppointmentsTable(e.target.value);
    });
  }

  // Auto-refresh stats every 4 seconds
  setInterval(() => {
    renderAdminOverview();
  }, 4000);
}

function renderAdminOverview() {
  const stats = GovQueueStore.getAdminStats();

  // Populate KPIs
  const totalAptsEl = document.getElementById("kpiTotalApts");
  const totalTokensEl = document.getElementById("kpiTotalTokens");
  const totalWaitingEl = document.getElementById("kpiTotalWaiting");
  const totalCompletedEl = document.getElementById("kpiTotalCompleted");
  const activeDesksEl = document.getElementById("kpiActiveDesks");

  if (totalAptsEl) totalAptsEl.textContent = stats.totalAppointments;
  if (totalTokensEl) totalTokensEl.textContent = stats.totalTokensToday;
  if (totalWaitingEl) totalWaitingEl.textContent = stats.totalWaiting;
  if (totalCompletedEl) totalCompletedEl.textContent = stats.totalCompleted;
  if (activeDesksEl) activeDesksEl.textContent = stats.activeDesksCount;

  // Render Live Desks Monitor Grid
  renderDesksMonitor(stats.deskStats);

  // Render Appointments
  const filterVal = document.getElementById("adminOfficeFilter") ? document.getElementById("adminOfficeFilter").value : "ALL";
  renderAppointmentsTable(filterVal);

  // Render Printable QR Sheet
  renderAdminQrSheet();
}

function renderDesksMonitor(deskStats) {
  const grid = document.getElementById("adminDesksGrid");
  if (!grid) return;

  grid.innerHTML = "";

  deskStats.forEach(desk => {
    const card = document.createElement("div");
    card.className = "office-card";
    card.style.position = "relative";
    card.style.borderLeft = desk.waitingCount > 3 ? "4px solid var(--gov-saffron)" : "4px solid var(--gov-green)";

    card.innerHTML = `
      <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 0.5rem;">
        <div>
          <span style="font-size: 0.72rem; font-weight: 700; color: var(--gov-slate-500); text-transform: uppercase;">
            ${desk.officeName}
          </span>
          <h4 style="font-size: 1.05rem; margin-top: 2px;">${desk.name}</h4>
        </div>
        <span class="pulse-indicator" style="font-size: 0.7rem; padding: 0.15rem 0.5rem;">ACTIVE</span>
      </div>

      <div style="font-size: 0.82rem; color: var(--gov-slate-600); margin-bottom: 1rem;">
        Officer: <strong>${desk.officerName}</strong> (${desk.officerDesignation})
      </div>

      <div style="background: var(--gov-slate-50); border-radius: var(--radius-md); padding: 0.85rem; display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; border: 1px solid var(--gov-slate-200);">
        <div>
          <span style="font-size: 0.7rem; color: var(--gov-slate-500); text-transform: uppercase; font-weight: 600;">Currently Serving</span>
          <div style="font-family: var(--font-mono); font-size: 1.25rem; font-weight: 800; color: var(--gov-navy-900);">
            ${desk.currentServingToken}
          </div>
        </div>
        <div style="text-align: right;">
          <span style="font-size: 0.7rem; color: var(--gov-slate-500); text-transform: uppercase; font-weight: 600;">In Queue</span>
          <div style="font-size: 1.25rem; font-weight: 800; color: ${desk.waitingCount > 0 ? 'var(--gov-saffron-dark)' : 'var(--gov-slate-500)'};">
            ${desk.waitingCount}
          </div>
        </div>
      </div>

      <div style="display: flex; justify-content: space-between; align-items: center;">
        <span style="font-size: 0.78rem; color: var(--gov-slate-500);">Served today: <strong>${desk.completedCount}</strong></span>
        <a href="../staff/dashboard.html?desk=${desk.id}" target="_blank" class="btn btn-outline btn-sm">
          Open Desk Operator ↗
        </a>
      </div>
    `;
    grid.appendChild(card);
  });
}

function renderAppointmentsTable(officeFilter = "ALL") {
  const tbody = document.getElementById("adminAptsTableBody");
  if (!tbody) return;

  let apts = GovQueueStore.getAppointments();
  if (officeFilter !== "ALL") {
    apts = apts.filter(a => a.officeId === officeFilter);
  }

  tbody.innerHTML = "";

  if (apts.length === 0) {
    tbody.innerHTML = `<tr><td colspan="7" style="text-align: center; color: var(--gov-slate-500); padding: 1.5rem;">No appointments found for this filter.</td></tr>`;
    return;
  }

  apts.forEach(apt => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td><span style="font-family: var(--font-mono); font-weight: 700; color: var(--gov-navy-900); font-size: 0.85rem;">${apt.bookingId}</span></td>
      <td><strong>${apt.citizenName}</strong><br><small style="color: var(--gov-slate-500);">${apt.phone}</small></td>
      <td><span style="text-transform: capitalize;">${apt.officeId}</span></td>
      <td>${apt.serviceName}</td>
      <td>${apt.date} (${apt.timeSlot})</td>
      <td>
        <span class="token-badge-status ${apt.status === 'CHECKED_IN' ? 'token-badge-serving' : 'token-badge-waiting'}" style="margin: 0; padding: 0.2rem 0.5rem; font-size: 0.72rem;">
          ${apt.status} ${apt.tokenId ? '(' + apt.tokenId + ')' : ''}
        </span>
      </td>
    `;
    tbody.appendChild(tr);
  });
}

function renderAdminQrSheet() {
  const container = document.getElementById("adminQrSheet");
  if (!container) return;

  const desks = GovQueueStore.getAllDesks();
  container.innerHTML = "";

  desks.forEach(desk => {
    const div = document.createElement("div");
    div.style.background = "#ffffff";
    div.style.border = "2px solid #0f2e5a";
    div.style.borderRadius = "8px";
    div.style.padding = "1rem";
    div.style.textAlign = "center";

    const svgQr = window.GovQR ? GovQR.generateSVG(desk.qrCode, 130) : "[QR Code]";

    div.innerHTML = `
      <div style="font-size: 0.65rem; font-weight: 700; color: var(--gov-navy-700); letter-spacing: 0.05em; text-transform: uppercase;">
        GOVERNMENT OF PUBLIC SERVICES
      </div>
      <h4 style="font-size: 0.95rem; margin: 4px 0; color: var(--gov-navy-900);">${desk.name}</h4>
      <div style="font-size: 0.75rem; color: var(--gov-slate-500); margin-bottom: 0.5rem;">${desk.officeName}</div>
      <div style="margin: 0 auto; display: inline-block;">
        ${svgQr}
      </div>
      <div style="font-family: var(--font-mono); font-size: 0.78rem; font-weight: 700; margin-top: 0.4rem; color: var(--gov-navy-900);">
        ${desk.qrCode}
      </div>
      <div style="font-size: 0.68rem; color: var(--gov-slate-400); margin-top: 0.25rem;">
        Scan at counter to join queue
      </div>
    `;
    container.appendChild(div);
  });
}

window.handleAdminLogout = function() {
  sessionStorage.removeItem("gov_admin_user");
  window.location.href = "index.html";
};
